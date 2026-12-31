
package com.sh.sh.pos.system.subscription.service;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.subscription.dto.request.CreateSubscriptionPlanRequest;
import com.sh.sh.pos.system.subscription.dto.request.UpdateSubscriptionPlanRequest;
import com.sh.sh.pos.system.subscription.dto.response.SubscriptionPlanResponse;
import com.sh.sh.pos.system.subscription.mapper.SubscriptionPlanMapper;
import com.sh.sh.pos.system.subscription.model.SubscriptionPlan;
import com.sh.sh.pos.system.subscription.repository.SubscriptionPlanRepository;


import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscriptionPlanServiceImpl
        implements SubscriptionPlanService {

    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final SubscriptionPlanMapper subscriptionPlanMapper;

    // --------------------------------------------------
    // CREATE PLAN
    // --------------------------------------------------

    @Override
    @Transactional
    public SubscriptionPlanResponse createPlan(
            CreateSubscriptionPlanRequest request
    ) {

        if (subscriptionPlanRepository.existsByCode(request.code())) {
            throw new UserException(
                    "Subscription plan code already exists"
            );
        }

        SubscriptionPlan plan =
                subscriptionPlanMapper.toEntity(request);

        SubscriptionPlan savedPlan =
                subscriptionPlanRepository.save(plan);

        return subscriptionPlanMapper.toResponse(savedPlan);
    }

    // --------------------------------------------------
    // UPDATE PLAN
    // --------------------------------------------------

    @Override
    @Transactional
    public SubscriptionPlanResponse updatePlan(
            Long planId,
            UpdateSubscriptionPlanRequest request
    ) {

        SubscriptionPlan plan =
                subscriptionPlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new UserException(
                                        "Subscription plan not found"
                                )
                        );

        subscriptionPlanMapper.updateEntity(request, plan);

        SubscriptionPlan updatedPlan =
                subscriptionPlanRepository.save(plan);

        return subscriptionPlanMapper.toResponse(updatedPlan);
    }

    // --------------------------------------------------
    // GET PLAN BY ID
    // --------------------------------------------------

    @Override
    public SubscriptionPlanResponse getPlanById(Long planId) {

        SubscriptionPlan plan =
                subscriptionPlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new UserException(
                                        "Subscription plan not found"
                                )
                        );

        return subscriptionPlanMapper.toResponse(plan);
    }

    // --------------------------------------------------
    // GET ALL ACTIVE PLANS
    // --------------------------------------------------

    @Override
    public List<SubscriptionPlanResponse> getAllActivePlans() {

        List<SubscriptionPlan> plans =
                subscriptionPlanRepository
                        .findAllByIsActiveTrueOrderByPriceAsc();

        return subscriptionPlanMapper.toResponseList(plans);
    }

    // --------------------------------------------------
    // DEACTIVATE PLAN
    // --------------------------------------------------

    @Override
    @Transactional
    public void deactivatePlan(Long planId) {

        SubscriptionPlan plan =
                subscriptionPlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new UserException(
                                        "Subscription plan not found"
                                )
                        );

        if (!Boolean.TRUE.equals(plan.getIsActive())) {
            throw new UserException(
                    "Subscription plan is already inactive"
            );
        }

        plan.setIsActive(false);

        subscriptionPlanRepository.save(plan);
    }
}
