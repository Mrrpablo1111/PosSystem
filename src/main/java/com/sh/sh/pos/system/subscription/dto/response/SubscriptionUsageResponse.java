
package com.sh.sh.pos.system.subscription.dto.response;

public record SubscriptionUsageResponse(

        long staffUsed,

        Integer staffLimit,

        Long staffRemaining,

        boolean staffUnlimited

) {
}
