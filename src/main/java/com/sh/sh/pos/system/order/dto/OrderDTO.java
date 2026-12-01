package com.sh.sh.pos.system.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;
import com.sh.sh.pos.system.customer.model.Customer;
import com.sh.sh.pos.system.user.dto.UserDTO;

import lombok.Builder;
import lombok.Data;


public record OrderDTO(
		Long id,
		String receiptNumber,
		BigDecimal totalAmount,
		BigDecimal taxAmount,
		BigDecimal discountAmount,
		BigDecimal grandTotal,
		Long branchId,
		Long cashierId,
		Long customerId,
		PaymentType paymentType,
		OrderStatus status,
		LocalDateTime createdAt,
		List<OrderItemDTO> items
) {
}