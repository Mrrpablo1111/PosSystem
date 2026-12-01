package com.sh.sh.pos.system.order.dto;

import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummaryDTO(
        Long id,
        String receiptNumber,
        BigDecimal totalAmount,
        BigDecimal taxAmount,
        BigDecimal discountAmount,
        BigDecimal grandTotal,
        Long cashierId,
        Long customerId,
        PaymentType paymentType,
        OrderStatus status,
        LocalDateTime createdAt
) {
}