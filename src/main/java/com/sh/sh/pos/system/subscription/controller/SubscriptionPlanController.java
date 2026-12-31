
package com.sh.sh.pos.system.subscription.controller;

import com.sh.sh.pos.system.subscription.dto.request.CreateSubscriptionPlanRequest;
import com.sh.sh.pos.system.subscription.dto.request.UpdateSubscriptionPlanRequest;
import com.sh.sh.pos.system.subscription.dto.response.SubscriptionPlanResponse;
import com.sh.sh.pos.system.subscription.service.SubscriptionPlanService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscription-plans")
@RequiredArgsConstructor
public class SubscriptionPlanController {

    private final SubscriptionPlanService subscriptionPlanService;

    // --------------------------------------------------
    // CREATE PLAN
    // --------------------------------------------------

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<SubscriptionPlanResponse> createPlan(
            @Valid @RequestBody CreateSubscriptionPlanRequest request
    ) {

        SubscriptionPlanResponse response =
                subscriptionPlanService.createPlan(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // --------------------------------------------------
    // UPDATE PLAN
    // --------------------------------------------------

    @PutMapping("/{planId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<SubscriptionPlanResponse> updatePlan(
            @PathVariable Long planId,
            @Valid @RequestBody UpdateSubscriptionPlanRequest request
    ) {

        SubscriptionPlanResponse response =
                subscriptionPlanService.updatePlan(planId, request);

        return ResponseEntity.ok(response);
    }

    // --------------------------------------------------
    // GET PLAN BY ID
    // --------------------------------------------------

    @GetMapping("/{planId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<SubscriptionPlanResponse> getPlanById(
            @PathVariable Long planId
    ) {

        return ResponseEntity.ok(
                subscriptionPlanService.getPlanById(planId)
        );
    }

    // --------------------------------------------------
    // GET ALL ACTIVE PLANS
    // --------------------------------------------------

    @GetMapping("/active")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STORE_ADMIN')")
    public ResponseEntity<List<SubscriptionPlanResponse>> getAllActivePlans() {

        return ResponseEntity.ok(
                subscriptionPlanService.getAllActivePlans()
        );
    }

    // --------------------------------------------------
    // DEACTIVATE PLAN
    // --------------------------------------------------

    @PatchMapping("/{planId}/deactivate")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deactivatePlan(
            @PathVariable Long planId
    ) {

        subscriptionPlanService.deactivatePlan(planId);

        return ResponseEntity.noContent().build();
    }
}
