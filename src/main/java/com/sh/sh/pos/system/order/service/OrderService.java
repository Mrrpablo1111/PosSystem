package com.sh.sh.pos.system.order.service;

import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;
import com.sh.sh.pos.system.order.dto.OrderDTO;
import com.sh.sh.pos.system.order.dto.OrderSummaryDTO;
import com.sh.sh.pos.system.order.dto.request.OrderCreateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
	OrderDTO createOrder(OrderCreateRequest request);

	OrderDTO getOrderById(Long id);

	Page<OrderSummaryDTO> getOrdersByBranch(
			Long branchId,
			Long customerId,
			Long cashierId,
			PaymentType paymentType,
			OrderStatus status,
			LocalDateTime from,
			LocalDateTime to,
			Pageable pageable
	);

	void deleteOrder(Long id);
}
