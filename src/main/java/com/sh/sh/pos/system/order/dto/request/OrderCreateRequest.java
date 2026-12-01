package com.sh.sh.pos.system.order.dto.request;

import com.sh.sh.pos.system.domain.PaymentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record OrderCreateRequest(

        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @NotNull(message = "Payment type is required")
        PaymentType paymentType,

        @NotEmpty(message = "An order must contain at least one item")
        List<@Valid OrderItemCreateRequest> items

) {
}
