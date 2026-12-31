
package com.sh.sh.pos.system.subscription.dto.response;

import java.time.LocalDateTime;

import com.sh.sh.pos.system.subscription.domain.SubscriptionStatus;

public record CurrentSubscriptionResponse(

        Long id,

        Long storeId,

        Long planId,

        String planName,

        String planCode,

        SubscriptionStatus status,

        LocalDateTime startDate,

        LocalDateTime endDate,

        LocalDateTime trialEndDate,

        Integer maxBranches,

        Integer maxStaff,

        Integer maxProducts,

        Integer maxWarehouses,

        Integer maxMonthlyTransactions,

        LocalDateTime createdAt

) {
}
