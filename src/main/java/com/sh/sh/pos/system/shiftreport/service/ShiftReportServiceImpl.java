package com.sh.sh.pos.system.shiftreport.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.order.model.Order;
import com.sh.sh.pos.system.order.model.OrderItem;
import com.sh.sh.pos.system.order.repository.OrderRepository;
import com.sh.sh.pos.system.payment.model.PaymentSummary;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.refund.model.Refund;
import com.sh.sh.pos.system.refund.repository.RefundRepository;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.shiftreport.dto.request.StartShiftRequest;
import com.sh.sh.pos.system.shiftreport.dto.response.ShiftReportDTO;
import com.sh.sh.pos.system.shiftreport.mapper.ShiftReportMapper;
import com.sh.sh.pos.system.shiftreport.model.ShiftReport;
import com.sh.sh.pos.system.shiftreport.repository.ShiftReportRepository;
import com.sh.sh.pos.system.shiftreport.service.ShiftReportService;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShiftReportServiceImpl implements ShiftReportService {

	private static final BigDecimal ZERO = BigDecimal.ZERO;
	private static final int MONEY_SCALE = 2;
	private static final int TOP_PRODUCTS_LIMIT = 5;
	private static final int RECENT_ORDERS_LIMIT = 5;

	private final ShiftReportRepository shiftReportRepository;
	private final OrderRepository orderRepository;
	private final RefundRepository refundRepository;
	private final BranchRepository branchRepository;
	private final UserRepository userRepository;

	private final SecurityUtil securityUtil;
	private final ShiftReportMapper shiftReportMapper;

	// -----------------------------------------------------
	// START SHIFT
	// -----------------------------------------------------

	@Override
	@Transactional
	public ShiftReportDTO startShift(StartShiftRequest request) {

		if (request == null) {
			throw new UserException("Shift request is required");
		}

		User authenticatedUser = securityUtil.getCurrentUser();

		// Lock the cashier row to serialize simultaneous start requests
		// for the same cashier.
		User cashier = userRepository.findByIdForUpdate(authenticatedUser.getId())
				.orElseThrow(() -> new UserException("Cashier not found"));

		Long branchId = request.getBranchId();

		if (branchId == null) {
			throw new UserException("Branch ID is required");
		}

		BigDecimal openingCash = validateMoney(
				request.getOpeningCash(),
				"Opening cash"
		);

		Branch branch = branchRepository.findById(branchId)
				.orElseThrow(() -> new UserException("Branch not found"));

		requireBranchAccess(cashier, branch);

		boolean hasActiveShift =
				shiftReportRepository.existsByCashierAndShiftEndIsNull(cashier);

		if (hasActiveShift) {
			throw new UserException("You already have an active shift");
		}

		ShiftReport report = ShiftReport.builder()
				.cashier(cashier)
				.branch(branch)
				.shiftStart(LocalDateTime.now())
				.openingCash(openingCash)
				.totalSales(ZERO)
				.totalRefunds(ZERO)
				.netSale(ZERO)
				.totalOrder(0)
				.build();

		ShiftReport savedReport = shiftReportRepository.save(report);

		log.info(
				"Shift started: shiftId={}, cashierId={}, branchId={}",
				savedReport.getId(),
				cashier.getId(),
				branch.getId()
		);

		return shiftReportMapper.toDTO(savedReport);
	}

	// -----------------------------------------------------
	// END SHIFT
	// -----------------------------------------------------

	@Override
	@Transactional
	public ShiftReportDTO endShift(BigDecimal closingCash) {

		User cashier = securityUtil.getCurrentUser();

		BigDecimal actualClosingCash = validateMoney(
				closingCash,
				"Closing cash"
		);

		ShiftReport report = getActiveShift(cashier);

		requireReportAccess(cashier, report);

		LocalDateTime shiftEnd = LocalDateTime.now();

		if (shiftEnd.isBefore(report.getShiftStart())) {
			throw new UserException("Shift end cannot be before shift start");
		}

		ShiftMetrics metrics = calculateMetrics(report, shiftEnd);

		BigDecimal expectedCash = calculateExpectedCash(
				report.getOpeningCash(),
				metrics.cashSales(),
				metrics.cashRefunds()
		);

		BigDecimal cashDifference =
				actualClosingCash.subtract(expectedCash);

		report.setShiftEnd(shiftEnd);
		report.setClosingCash(actualClosingCash);
		report.setExpectedCash(expectedCash);
		report.setCashDifference(cashDifference);

		applyMetrics(report, metrics);

		ShiftReport savedReport = shiftReportRepository.save(report);

		log.info(
				"Shift ended: shiftId={}, cashierId={}, netSale={}, cashDifference={}",
				savedReport.getId(),
				cashier.getId(),
				savedReport.getNetSale(),
				savedReport.getCashDifference()
		);

		return toDTO(savedReport, metrics, expectedCash, cashDifference);
	}

	// -----------------------------------------------------
	// CURRENT SHIFT PROGRESS
	// -----------------------------------------------------

	@Override
	public ShiftReportDTO getCurrentShiftProgress() {

		User cashier = securityUtil.getCurrentUser();

		ShiftReport report = getActiveShift(cashier);

		requireReportAccess(cashier, report);

		ShiftMetrics metrics = calculateMetrics(
				report,
				LocalDateTime.now()
		);

		BigDecimal expectedCash = calculateExpectedCash(
				report.getOpeningCash(),
				metrics.cashSales(),
				metrics.cashRefunds()
		);

		// There is no closing cash until the shift is ended.
		return toDTO(report, metrics, expectedCash, null);
	}

	// -----------------------------------------------------
	// GET SHIFT REPORT BY ID
	// -----------------------------------------------------

	@Override
	public ShiftReportDTO getShiftReportById(Long id) {

		if (id == null) {
			throw new UserException("Shift report ID is required");
		}

		User currentUser = securityUtil.getCurrentUser();

		ShiftReport report = shiftReportRepository.findById(id)
				.orElseThrow(() -> new UserException("Shift report not found"));

		requireReportAccess(currentUser, report);

		ShiftMetrics metrics = calculateMetrics(
				report,
				getEffectiveShiftEnd(report)
		);

		return toDTO(
				report,
				metrics,
				report.getExpectedCash(),
				report.getCashDifference()
		);
	}

	// -----------------------------------------------------
	// GET SHIFT REPORT BY CASHIER AND DATE
	// -----------------------------------------------------

	@Override
	public ShiftReportDTO getShiftReportByCashierAndDate(
			Long cashierId,
			LocalDate date
	) {

		if (cashierId == null || date == null) {
			throw new UserException("Cashier ID and date are required");
		}

		User currentUser = securityUtil.getCurrentUser();

		User cashier = userRepository.findById(cashierId)
				.orElseThrow(() -> new UserException("Cashier not found"));

		LocalDateTime from = date.atStartOfDay();
		LocalDateTime to = date.plusDays(1).atStartOfDay();

		List<ShiftReport> reports =
				shiftReportRepository
						.findByCashierAndShiftStartGreaterThanEqualAndShiftStartLessThanOrderByShiftStartDesc(
								cashier,
								from,
								to
						);

		ShiftReport report = reports.stream()
				.findFirst()
				.orElseThrow(() ->
						new UserException("No shift report found for this date")
				);

		requireReportAccess(currentUser, report);

		ShiftMetrics metrics = calculateMetrics(
				report,
				getEffectiveShiftEnd(report)
		);

		return toDTO(
				report,
				metrics,
				report.getExpectedCash(),
				report.getCashDifference()
		);
	}

	// -----------------------------------------------------
	// GET REPORTS BY CASHIER
	// -----------------------------------------------------

	@Override
	public List<ShiftReportDTO> getShiftReportsByCashier(Long cashierId) {

		if (cashierId == null) {
			throw new UserException("Cashier ID is required");
		}

		User currentUser = securityUtil.getCurrentUser();

		User cashier = userRepository.findById(cashierId)
				.orElseThrow(() -> new UserException("Cashier not found"));

		List<ShiftReport> reports =
				shiftReportRepository.findByCashierOrderByShiftStartDesc(cashier);

		return reports.stream()
				.map(report -> {
					requireReportAccess(currentUser, report);

					ShiftMetrics metrics = calculateMetrics(
							report,
							getEffectiveShiftEnd(report)
					);

					return toDTO(
							report,
							metrics,
							report.getExpectedCash(),
							report.getCashDifference()
					);
				})
				.toList();
	}

	// -----------------------------------------------------
	// GET REPORTS BY BRANCH
	// -----------------------------------------------------

	@Override
	public List<ShiftReportDTO> getShiftReportsByBranch(Long branchId) {

		if (branchId == null) {
			throw new UserException("Branch ID is required");
		}

		User currentUser = securityUtil.getCurrentUser();

		Branch branch = branchRepository.findById(branchId)
				.orElseThrow(() -> new UserException("Branch not found"));

		requireBranchAccess(currentUser, branch);

		if (currentUser.getRole() == UserRole.ROLE_BRANCH_CASHIER) {
			throw new AccessDeniedException(
					"Cashiers cannot view all shift reports in a branch"
			);
		}

		List<ShiftReport> reports =
				shiftReportRepository.findByBranchIdOrderByShiftStartDesc(branchId);

		return reports.stream()
				.map(report -> {
					requireReportAccess(currentUser, report);

					ShiftMetrics metrics = calculateMetrics(
							report,
							getEffectiveShiftEnd(report)
					);

					return toDTO(
							report,
							metrics,
							report.getExpectedCash(),
							report.getCashDifference()
					);
				})
				.toList();
	}

	// -----------------------------------------------------
	// CALCULATE SHIFT METRICS
	// -----------------------------------------------------

	private ShiftMetrics calculateMetrics(
			ShiftReport report,
			LocalDateTime shiftEnd
	) {

		Long branchId = report.getBranch().getId();
		Long cashierId = report.getCashier().getId();
		LocalDateTime shiftStart = report.getShiftStart();

		if (shiftEnd.isBefore(shiftStart)) {
			throw new UserException("Invalid shift time range");
		}

		List<Order> orders = orderRepository.findCompletedOrdersForShift(
				branchId,
				cashierId,
				OrderStatus.COMPLETED,
				shiftStart,
				shiftEnd
		);

		List<Refund> refunds =
				refundRepository.findRefundsForShift(
						branchId,
						cashierId,
						shiftStart,
						shiftEnd
				);

		BigDecimal totalSales = sum(
				orders.stream()
						.map(Order::getGrandTotal)
						.toList()
		);

		BigDecimal totalRefunds = sum(
				refunds.stream()
						.map(Refund::getAmount)
						.toList()
		);

		BigDecimal cashSales = sum(
				orders.stream()
						.filter(order -> order.getPaymentType() == PaymentType.CASH)
						.map(Order::getGrandTotal)
						.toList()
		);

		BigDecimal cashRefunds = sum(
				refunds.stream()
						.filter(refund -> refund.getPaymentType() == PaymentType.CASH)
						.map(Refund::getAmount)
						.toList()
		);

		BigDecimal netSale = totalSales.subtract(totalRefunds);

		return new ShiftMetrics(
				totalSales,
				totalRefunds,
				netSale,
				orders.size(),
				cashSales,
				cashRefunds,
				buildPaymentSummaries(orders, totalSales),
				getTopSellingProducts(orders),
				getRecentOrders(orders),
				refunds
		);
	}

	// -----------------------------------------------------
	// PAYMENT SUMMARIES
	// -----------------------------------------------------

	private List<PaymentSummary> buildPaymentSummaries(
			List<Order> orders,
			BigDecimal totalSales
	) {

		Map<PaymentType, List<Order>> groupedOrders = orders.stream()
				.filter(order -> order.getPaymentType() != null)
				.collect(Collectors.groupingBy(
						Order::getPaymentType,
						LinkedHashMap::new,
						Collectors.toList()
				));

		List<PaymentSummary> summaries = new ArrayList<>();

		for (Map.Entry<PaymentType, List<Order>> entry : groupedOrders.entrySet()) {

			BigDecimal amount = sum(
					entry.getValue().stream()
							.map(Order::getGrandTotal)
							.toList()
			);

			BigDecimal percentage = ZERO;

			if (totalSales.compareTo(ZERO) > 0) {
				percentage = amount
						.multiply(BigDecimal.valueOf(100))
						.divide(totalSales, 2, RoundingMode.HALF_UP);
			}

			PaymentSummary summary = new PaymentSummary();
			summary.setType(entry.getKey());
			summary.setTotalAmount(amount);
			summary.setTransactionCount(entry.getValue().size());
			summary.setPercentage(percentage);

			summaries.add(summary);
		}

		return summaries;
	}

	// -----------------------------------------------------
	// TOP SELLING PRODUCTS
	// -----------------------------------------------------

	private List<Product> getTopSellingProducts(List<Order> orders) {

		Map<Long, ProductSales> productSales = new LinkedHashMap<>();

		for (Order order : orders) {

			if (order.getItems() == null) {
				continue;
			}

			for (OrderItem item : order.getItems()) {

				Product product = item.getProduct();

				if (product == null
						|| product.getId() == null
						|| item.getQuantity() == null) {
					continue;
				}

				productSales.merge(
						product.getId(),
						new ProductSales(product, item.getQuantity().longValue()),
						(existing, incoming) -> new ProductSales(
								existing.product(),
								existing.quantity() + incoming.quantity()
						)
				);
			}
		}

		return productSales.values().stream()
				.sorted(
						Comparator.comparingLong(ProductSales::quantity)
								.reversed()
				)
				.limit(TOP_PRODUCTS_LIMIT)
				.map(ProductSales::product)
				.toList();
	}

	// -----------------------------------------------------
	// RECENT ORDERS
	// -----------------------------------------------------

	private List<Order> getRecentOrders(List<Order> orders) {

		return orders.stream()
				.sorted(
						Comparator.comparing(
								Order::getCreatedAt,
								Comparator.nullsLast(Comparator.reverseOrder())
						)
				)
				.limit(RECENT_ORDERS_LIMIT)
				.toList();
	}

	// -----------------------------------------------------
	// DTO MAPPING
	// -----------------------------------------------------

	private ShiftReportDTO toDTO(
			ShiftReport report,
			ShiftMetrics metrics,
			BigDecimal expectedCash,
			BigDecimal cashDifference
	) {

		ShiftReportDTO dto = shiftReportMapper.toDTO(report);

		dto.setTotalSales(metrics.totalSales());
		dto.setTotalRefunds(metrics.totalRefunds());
		dto.setNetSale(metrics.netSale());
		dto.setTotalOrder(metrics.totalOrders());

		dto.setExpectedCash(expectedCash);
		dto.setCashDifference(cashDifference);

		dto.setPaymentSummaries(metrics.paymentSummaries());

		dto.setTopSellingProducts(
				metrics.topSellingProducts().stream()
						.map(shiftReportMapper::toProductDTO)
						.toList()
		);

		dto.setRecentOrders(
				metrics.recentOrders().stream()
						.map(shiftReportMapper::toOrderDTO)
						.toList()
		);

		dto.setRefunds(
				metrics.refunds().stream()
						.map(shiftReportMapper::toRefundDTO)
						.toList()
		);

		return dto;
	}

	private void applyMetrics(ShiftReport report, ShiftMetrics metrics) {

		report.setTotalSales(metrics.totalSales());
		report.setTotalRefunds(metrics.totalRefunds());
		report.setNetSale(metrics.netSale());
		report.setTotalOrder(metrics.totalOrders());
	}

	// -----------------------------------------------------
	// CASH CALCULATION
	// -----------------------------------------------------

	private BigDecimal calculateExpectedCash(
			BigDecimal openingCash,
			BigDecimal cashSales,
			BigDecimal cashRefunds
	) {

		return openingCash
				.add(cashSales)
				.subtract(cashRefunds)
				.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
	}

	// -----------------------------------------------------
	// ACTIVE SHIFT
	// -----------------------------------------------------

	private ShiftReport getActiveShift(User cashier) {

		return shiftReportRepository
				.findTopByCashierAndShiftEndIsNullOrderByShiftStartDesc(cashier)
				.orElseThrow(() -> new UserException("No active shift found"));
	}

	private LocalDateTime getEffectiveShiftEnd(ShiftReport report) {

		return report.getShiftEnd() != null
				? report.getShiftEnd()
				: LocalDateTime.now();
	}

	// -----------------------------------------------------
	// AUTHORIZATION
	// -----------------------------------------------------

	private void requireBranchAccess(User user, Branch branch) {

		if (user == null || user.getRole() == null || branch == null) {
			throw new AccessDeniedException("Access denied");
		}

		UserRole role = user.getRole();

		if (role == UserRole.ROLE_ADMIN) {
			return;
		}

		Store store = branch.getStore();

		if (store == null) {
			throw new AccessDeniedException("Branch has no assigned store");
		}

		if (role == UserRole.ROLE_STORE_ADMIN) {

			boolean isOwner = store.getStoreAdmin() != null
					&& Objects.equals(
					store.getStoreAdmin().getId(),
					user.getId()
			);

			if (!isOwner) {
				throw new AccessDeniedException(
						"You are not authorized to access this store"
				);
			}

			return;
		}

		if (role == UserRole.ROLE_STORE_MANAGER) {

			boolean belongsToStore = user.getStore() != null
					&& Objects.equals(
					user.getStore().getId(),
					store.getId()
			);

			if (!belongsToStore) {
				throw new AccessDeniedException(
						"You are not authorized to access this store"
				);
			}

			return;
		}

		if (role == UserRole.ROLE_BRANCH_MANAGER
				|| role == UserRole.ROLE_BRANCH_CASHIER) {

			boolean assignedToBranch = user.getBranch() != null
					&& Objects.equals(
					user.getBranch().getId(),
					branch.getId()
			);

			if (!assignedToBranch) {
				throw new AccessDeniedException(
						"You are not authorized to access this branch"
				);
			}

			return;
		}

		throw new AccessDeniedException(
				"Your role is not allowed to access this branch"
		);
	}

	private void requireReportAccess(User user, ShiftReport report) {

		if (report == null
				|| report.getBranch() == null
				|| report.getCashier() == null) {
			throw new AccessDeniedException("Invalid shift report");
		}

		requireBranchAccess(user, report.getBranch());

		if (user.getRole() == UserRole.ROLE_BRANCH_CASHIER
				&& !Objects.equals(
				user.getId(),
				report.getCashier().getId()
		)) {

			throw new AccessDeniedException(
					"You can only access your own shift reports"
			);
		}
	}

	// -----------------------------------------------------
	// VALIDATION / HELPERS
	// -----------------------------------------------------

	private BigDecimal validateMoney(BigDecimal amount, String fieldName) {

		if (amount == null || amount.compareTo(ZERO) < 0) {
			throw new UserException(
					fieldName + " must be zero or greater"
			);
		}

		return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
	}

	private BigDecimal sum(List<BigDecimal> amounts) {

		return amounts.stream()
				.filter(Objects::nonNull)
				.reduce(ZERO, BigDecimal::add);
	}

	private record ProductSales(Product product, long quantity) {}

	private record ShiftMetrics(
			BigDecimal totalSales,
			BigDecimal totalRefunds,
			BigDecimal netSale,
			int totalOrders,
			BigDecimal cashSales,
			BigDecimal cashRefunds,
			List<PaymentSummary> paymentSummaries,
			List<Product> topSellingProducts,
			List<Order> recentOrders,
			List<Refund> refunds
	) {}
}
