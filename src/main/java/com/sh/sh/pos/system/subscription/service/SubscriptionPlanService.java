
package com.sh.sh.pos.system.subscription.service;

import java.util.List;

import com.sh.sh.pos.system.subscription.dto.request.CreateSubscriptionPlanRequest;
import com.sh.sh.pos.system.subscription.dto.request.UpdateSubscriptionPlanRequest;
import com.sh.sh.pos.system.subscription.dto.response.SubscriptionPlanResponse;

public interface SubscriptionPlanService {

    SubscriptionPlanResponse createPlan(
            CreateSubscriptionPlanRequest request
    );

    SubscriptionPlanResponse updatePlan(
            Long planId,
            UpdateSubscriptionPlanRequest request
    );

    SubscriptionPlanResponse getPlanById(Long planId);

    List<SubscriptionPlanResponse> getAllActivePlans();

    void deactivatePlan(Long planId);
}
