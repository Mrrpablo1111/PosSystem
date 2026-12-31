
package com.sh.sh.pos.system.subscription.dto.response;

import java.math.BigDecimal;

import com.sh.sh.pos.system.subscription.domain.BillingCycle;

public record SubscriptionPlanResponse(

        Long id,

        String name,

        String code,

        String description,

        BigDecimal price,

        String currency,

        BillingCycle billingCycle,

        Integer maxBranches,

        Integer maxStaff,

        Integer maxProducts,

        Integer maxWarehouses,

        Integer maxMonthlyTransactions,

        Integer trialDays,

        Boolean isActive

) {
}
