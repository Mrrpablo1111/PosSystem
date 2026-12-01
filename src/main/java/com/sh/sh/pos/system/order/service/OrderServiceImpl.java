package com.sh.sh.pos.system.order.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.sh.sh.pos.system.customer.model.Customer;
import com.sh.sh.pos.system.customer.repository.CustomerRepository;
import com.sh.sh.pos.system.order.dto.OrderSummaryDTO;
import com.sh.sh.pos.system.order.dto.request.OrderCreateRequest;
import com.sh.sh.pos.system.order.dto.request.OrderItemCreateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exceptions.UserException;
import com.sh.sh.pos.system.order.mapper.OrderMapper;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.order.model.Order;
import com.sh.sh.pos.system.order.model.OrderItem;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.order.dto.OrderDTO;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.order.repository.OrderRepository;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.user.service.UserService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
	private final BranchRepository branchRepository;
	private final ProductRepository productRepository;
	private final CustomerRepository customerRepository;
	private final UserService userService;
	private final OrderMapper orderMapper;

	@Override
	@Transactional
	public OrderDTO createOrder(OrderCreateRequest request) {

		// 1. Get the authenticated cashier.
		User cashier = userService.getCurrentUser();

		if (cashier == null) {
			throw new IllegalStateException("Authenticated cashier was not found");
		}

		// 2. Get the cashier's assigned branch.
		Branch branch = cashier.getBranch();

		if (branch == null) {
			throw new IllegalStateException(
					"The current cashier is not assigned to a branch"
			);
		}

		// 3. Validate and load the customer, if supplied.
		Customer customer = null;

		if (request.customerId() != null) {
			customer = customerRepository.findById(request.customerId())
					.orElseThrow(() ->
							new EntityNotFoundException(
									"Customer not found: " + request.customerId()
							)
					);

			// IMPORTANT:
			// Add a tenant/store ownership check here once the actual
			// Customer and Branch ownership relationships are confirmed.
		}

		// 4. Load all requested products in one database query.
		List<Long> productIds = request.items().stream()
				.map(OrderItemCreateRequest::productId)
				.distinct()
				.toList();

		Map<Long, Product> productsById = productRepository.findAllById(productIds)
				.stream()
				.collect(Collectors.toMap(Product::getId, Function.identity()));

		if (productsById.size() != productIds.size()) {
			List<Long> missingIds = productIds.stream()
					.filter(id -> !productsById.containsKey(id))
					.toList();

			throw new EntityNotFoundException(
					"Products not found: " + missingIds
			);
		}

		// 5. Create the order.
		Order order = Order.builder()
				.receiptNumber(generateReceiptNumber())
				.branch(branch)
				.cashier(cashier)
				.customer(customer)
				.paymentType(request.paymentType())
				.status(OrderStatus.COMPLETED)
				.totalAmount(BigDecimal.ZERO)
				.taxAmount(BigDecimal.ZERO)
				.discountAmount(BigDecimal.ZERO)
				.grandTotal(BigDecimal.ZERO)
				.build();

		// 6. Calculate item prices on the server.
		BigDecimal subtotal = BigDecimal.ZERO;

		for (OrderItemCreateRequest itemRequest : request.items()) {

			Product product = productsById.get(itemRequest.productId());

			if (product.getSellingPrice() == null
					|| product.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) {
				throw new IllegalStateException(
						"Product has an invalid selling price: " + product.getId()
				);
			}

			BigDecimal unitPrice = product.getSellingPrice();

			BigDecimal lineTotal = unitPrice.multiply(
					BigDecimal.valueOf(itemRequest.quantity())
			);

			OrderItem orderItem = OrderItem.builder()
					.product(product)
					.quantity(itemRequest.quantity())
					.unitPrice(unitPrice)
					.lineTotal(lineTotal)
					.build();

			order.addItem(orderItem);

			subtotal = subtotal.add(lineTotal);
		}

		// 7. Calculate order totals.
		// Tax and discount policies should be added as separate services
		// when your business rules are defined.
		BigDecimal tax = BigDecimal.ZERO;
		BigDecimal discount = BigDecimal.ZERO;

		BigDecimal grandTotal = subtotal
				.add(tax)
				.subtract(discount);

		if (grandTotal.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalStateException("Order total cannot be negative");
		}

		order.setTotalAmount(subtotal);
		order.setTaxAmount(tax);
		order.setDiscountAmount(discount);
		order.setGrandTotal(grandTotal);

		// 8. Save the order and its items in one transaction.
		Order savedOrder = orderRepository.save(order);

		return orderMapper.toDTO(savedOrder);
	}

	@Override
	public OrderDTO getOrderById(Long id) {

		if (id == null || id <= 0) {
			throw new IllegalArgumentException("Invalid order ID");
		}

		Order order = orderRepository.findById(id)
				.orElseThrow(() ->
						new EntityNotFoundException("Order not found: " + id)
				);

		// IMPORTANT:
		// Verify that the authenticated user is allowed to access
		// this order's branch before returning it.

		return orderMapper.toDTO(order);
	}

	@Override
	public Page<OrderSummaryDTO> getOrdersByBranch(
			Long branchId,
			Long customerId,
			Long cashierId,
			PaymentType paymentType,
			OrderStatus status,
			LocalDateTime from,
			LocalDateTime to,
			Pageable pageable) {

		validateHistoryRequest(branchId, from, to, pageable);

		if (!branchRepository.existsById(branchId)) {
			throw new EntityNotFoundException(
					"Branch not found: " + branchId
			);
		}

		// IMPORTANT:
		// Verify the current user's permission to access this branch.
		// A branch ID supplied in a URL is not proof of authorization.

		return orderRepository.findOrderSummaries(
				branchId,
				customerId,
				cashierId,
				paymentType,
				status,
				from,
				to,
				pageable
		);
	}

	@Override
	@Transactional
	public void deleteOrder(Long id) {

		if (id == null || id <= 0) {
			throw new IllegalArgumentException("Invalid order ID");
		}

		Order order = orderRepository.findById(id)
				.orElseThrow(() ->
						new EntityNotFoundException("Order not found: " + id)
				);

		// Never physically delete a completed financial transaction.
		// Use an auditable cancellation/refund workflow instead.
		if (order.getStatus() == OrderStatus.COMPLETED) {
			throw new IllegalStateException(
					"Completed orders cannot be deleted. Use the cancellation or refund process."
			);
		}

		// IMPORTANT:
		// Verify the current user's permission to modify this order.

		orderRepository.delete(order);
	}

	private void validateHistoryRequest(
			Long branchId,
			LocalDateTime from,
			LocalDateTime to,
			Pageable pageable) {

		if (branchId == null || branchId <= 0) {
			throw new IllegalArgumentException("Invalid branch ID");
		}

		if (from == null || to == null) {
			throw new IllegalArgumentException(
					"Both start and end dates are required"
			);
		}

		if (!from.isBefore(to)) {
			throw new IllegalArgumentException(
					"Start date must be earlier than end date"
			);
		}

		if (pageable == null || pageable.isUnpaged()) {
			throw new IllegalArgumentException(
					"Order history must use pagination"
			);
		}

		if (pageable.getPageSize() > 100) {
			throw new IllegalArgumentException(
					"Page size cannot exceed 100"
			);
		}
	}

	private String generateReceiptNumber() {
		return "ORD-" + UUID.randomUUID()
				.toString()
				.replace("-", "")
				.substring(0, 16)
				.toUpperCase();
	}

}
