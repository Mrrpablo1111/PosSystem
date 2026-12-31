
package com.sh.sh.pos.system.subscription.controller;

import com.sh.sh.pos.system.subscription.dto.request.SubscribeRequest;
import com.sh.sh.pos.system.subscription.dto.response.CurrentSubscriptionResponse;
import com.sh.sh.pos.system.subscription.dto.response.SubscriptionUsageResponse;
import com.sh.sh.pos.system.subscription.service.SubscriptionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    // -----------------------------------------------
    // GET CURRENT SUBSCRIPTION
    // -----------------------------------------------

    @GetMapping("/current")
    public ResponseEntity<CurrentSubscriptionResponse> getCurrentSubscription(
            @RequestParam Long storeId
    ) {

        return ResponseEntity.ok(
                subscriptionService.getCurrentSubscription(storeId)
        );
    }

    // -----------------------------------------------
    // GET SUBSCRIPTION USAGE
    // -----------------------------------------------

    @GetMapping("/usage")
    public ResponseEntity<SubscriptionUsageResponse> getStaffUsage(
            @RequestParam Long storeId
    ) {

        return ResponseEntity.ok(
                subscriptionService.getStaffUsage(storeId)
        );
    }

    // -----------------------------------------------
    // CREATE TRIAL SUBSCRIPTION
    // -----------------------------------------------

    @PostMapping("/trial")
    public ResponseEntity<CurrentSubscriptionResponse> createTrialSubscription(
            @RequestParam Long storeId,
            @RequestParam String planCode
    ) {

        CurrentSubscriptionResponse response =
                subscriptionService.createTrialSubscription(
                        storeId,
                        planCode
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // -----------------------------------------------
    // SUBSCRIBE TO PLAN
    // -----------------------------------------------

    @PostMapping("/subscribe")
    public ResponseEntity<CurrentSubscriptionResponse> subscribe(
            @RequestParam Long storeId,
            @Valid @RequestBody SubscribeRequest request
    ) {

        CurrentSubscriptionResponse response =
                subscriptionService.subscribe(
                        storeId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
