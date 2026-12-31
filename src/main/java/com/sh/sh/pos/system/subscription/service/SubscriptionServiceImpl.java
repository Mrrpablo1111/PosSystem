
package com.sh.sh.pos.system.subscription.service;

import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.subscription.domain.SubscriptionStatus;
import com.sh.sh.pos.system.subscription.dto.request.SubscribeRequest;
import com.sh.sh.pos.system.subscription.dto.response.CurrentSubscriptionResponse;
import com.sh.sh.pos.system.subscription.dto.response.SubscriptionUsageResponse;
import com.sh.sh.pos.system.subscription.mapper.StoreSubscriptionMapper;
import com.sh.sh.pos.system.subscription.model.StoreSubscription;
import com.sh.sh.pos.system.subscription.repository.StoreSubscriptionRepository;
import com.sh.sh.pos.system.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscriptionServiceImpl implements SubscriptionService {

    private final StoreSubscriptionRepository storeSubscriptionRepository;
    private final UserRepository userRepository;
    private final StoreSubscriptionMapper storeSubscriptionMapper;

    private static final List<UserRole> EMPLOYEE_ROLES = List.of(
            UserRole.ROLE_STORE_MANAGER,
            UserRole.ROLE_BRANCH_MANAGER,
            UserRole.ROLE_BRANCH_ADMIN,
            UserRole.ROLE_BRANCH_CASHIER,
            UserRole.ROLE_WAREHOUSE_MANAGER,
            UserRole.ROLE_WAREHOUSE_STAFF
    );

    private static final List<AccountStatus> EXCLUDED_ACCOUNT_STATUSES =
            List.of(
                    AccountStatus.INACTIVE,
                    AccountStatus.DEACTIVATED,
                    AccountStatus.REJECTED
            );

    private static final List<SubscriptionStatus> USABLE_SUBSCRIPTION_STATUSES =
            List.of(
                    SubscriptionStatus.ACTIVE,
                    SubscriptionStatus.TRIALING
            );

    // --------------------------------------------------
    // CURRENT SUBSCRIPTION
    // --------------------------------------------------

    @Override
    public CurrentSubscriptionResponse getCurrentSubscription(Long storeId) {

        StoreSubscription subscription = getUsableSubscription(storeId);

        return storeSubscriptionMapper.toCurrentResponse(subscription);
    }

    // --------------------------------------------------
    // STAFF USAGE
    // --------------------------------------------------

    @Override
    public SubscriptionUsageResponse getStaffUsage(Long storeId) {

        StoreSubscription subscription = getUsableSubscription(storeId);

        long staffUsed = countEmployees(storeId);

        Integer staffLimit = subscription.getMaxStaff();

        boolean unlimited = staffLimit == null;

        Long staffRemaining = unlimited
                ? null
                : Math.max(0L, staffLimit.longValue() - staffUsed);

        return new SubscriptionUsageResponse(
                staffUsed,
                staffLimit,
                staffRemaining,
                unlimited
        );
    }

    // --------------------------------------------------
    // VALIDATE STAFF LIMIT
    // --------------------------------------------------

    @Override
    @Transactional
    public void validateStaffLimit(Long storeId) {

        validateStoreId(storeId);

        StoreSubscription subscription =
                storeSubscriptionRepository
                        .findLatestSubscriptionForUpdate(
                                storeId,
                                USABLE_SUBSCRIPTION_STATUSES
                        )
                        .orElseThrow(() ->
                                new UserException(
                                        "Your store does not have an active subscription"
                                )
                        );

        Integer staffLimit = subscription.getMaxStaff();

        // NULL means unlimited staff.
        if (staffLimit == null) {
            return;
        }

        long staffUsed = countEmployees(storeId);

        if (staffUsed >= staffLimit) {
            throw new UserException(
                    "Your subscription staff limit has been reached. "
                            + "Your plan allows " + staffLimit
                            + " employees, but your store currently has "
                            + staffUsed
                            + ". Please upgrade your subscription."
            );
        }
    }

    // --------------------------------------------------
    // CREATE TRIAL SUBSCRIPTION
    // --------------------------------------------------

    @Override
    @Transactional
    public CurrentSubscriptionResponse createTrialSubscription(
            Long storeId,
            String planCode
    ) {

        throw new UnsupportedOperationException(
                "Trial subscription implementation is pending"
        );
    }

    // --------------------------------------------------
    // SUBSCRIBE
    // --------------------------------------------------

    @Override
    @Transactional
    public CurrentSubscriptionResponse subscribe(
            Long storeId,
            SubscribeRequest request
    ) {

        throw new UnsupportedOperationException(
                "Subscription activation implementation is pending"
        );
    }

    // --------------------------------------------------
    // PRIVATE HELPERS
    // --------------------------------------------------

    private StoreSubscription getUsableSubscription(Long storeId) {

        validateStoreId(storeId);

        return storeSubscriptionRepository
                .findFirstByStore_IdAndStatusOrderByCreatedAtDesc(
                        storeId,
                        SubscriptionStatus.ACTIVE
                )
                .or(() ->
                        storeSubscriptionRepository
                                .findFirstByStore_IdAndStatusOrderByCreatedAtDesc(
                                        storeId,
                                        SubscriptionStatus.TRIALING
                                )
                )
                .orElseThrow(() ->
                        new UserException(
                                "Your store does not have an active subscription"
                        )
                );
    }

    private long countEmployees(Long storeId) {

        return userRepository.countEmployeesByStoreId(
                storeId,
                EMPLOYEE_ROLES,
                EXCLUDED_ACCOUNT_STATUSES
        );
    }

    private void validateStoreId(Long storeId) {

        if (storeId == null) {
            throw new UserException("Store ID is required");
        }
    }
}
