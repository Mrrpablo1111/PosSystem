
package com.sh.sh.pos.system.subscription.service;

import com.sh.sh.pos.system.subscription.dto.request.SubscribeRequest;
import com.sh.sh.pos.system.subscription.dto.response.CurrentSubscriptionResponse;
import com.sh.sh.pos.system.subscription.dto.response.SubscriptionUsageResponse;

public interface SubscriptionService {

    // Get the store's current subscription.
    CurrentSubscriptionResponse getCurrentSubscription(Long storeId);

    // Get employee usage and staff limit.
    SubscriptionUsageResponse getStaffUsage(Long storeId);

    // Validate whether another employee can be created.
    void validateStaffLimit(Long storeId);

    // Start a trial subscription for a store.
    CurrentSubscriptionResponse createTrialSubscription(
            Long storeId,
            String planCode
    );

    // Subscribe a store to a plan.
    CurrentSubscriptionResponse subscribe(
            Long storeId,
            SubscribeRequest request
    );
}
