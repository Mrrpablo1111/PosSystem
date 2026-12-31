
package com.sh.sh.pos.system.subscription.dto.request;

import java.math.BigDecimal;

import com.sh.sh.pos.system.subscription.domain.BillingCycle;
import jakarta.validation.constraints.*;

public record CreateSubscriptionPlanRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotBlank
        @Size(max = 50)
        @Pattern(regexp = "^[A-Z0-9_]+$")
        String code,

        @Size(max = 500)
        String description,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 15, fraction = 4)
        BigDecimal price,

        @NotBlank
        @Size(min = 3, max = 3)
        String currency,

        @NotNull
        BillingCycle billingCycle,

        @PositiveOrZero
        Integer maxBranches,

        @PositiveOrZero
        Integer maxStaff,

        @PositiveOrZero
        Integer maxProducts,

        @PositiveOrZero
        Integer maxWarehouses,

        @PositiveOrZero
        Integer maxMonthlyTransactions,

        @NotNull
        @PositiveOrZero
        Integer trialDays

) {
}
