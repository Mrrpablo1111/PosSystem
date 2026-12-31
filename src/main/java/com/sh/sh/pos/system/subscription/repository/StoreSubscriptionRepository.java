
package com.sh.sh.pos.system.subscription.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sh.sh.pos.system.subscription.domain.SubscriptionStatus;
import com.sh.sh.pos.system.subscription.model.StoreSubscription;

@Repository
public interface StoreSubscriptionRepository
        extends JpaRepository<StoreSubscription, Long> {

    // Find subscriptions belonging to a store.
    List<StoreSubscription> findAllByStore_IdOrderByCreatedAtDesc(
            Long storeId
    );

    // Find the most recent subscription with a given status.
    Optional<StoreSubscription> findFirstByStore_IdAndStatusOrderByCreatedAtDesc(
            Long storeId,
            SubscriptionStatus status
    );

    // Find the latest subscription for a store.
    Optional<StoreSubscription> findFirstByStore_IdOrderByCreatedAtDesc(
            Long storeId
    );

    // Check whether a store has a subscription with a specific status.
    boolean existsByStore_IdAndStatus(
            Long storeId,
            SubscriptionStatus status
    );

    // Find a subscription belonging to a specific store.
    Optional<StoreSubscription> findByIdAndStore_Id(
            Long id,
            Long storeId
    );

    // Lock the latest subscription for a store.
    // Call this method inside a @Transactional service method.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ss
        FROM StoreSubscription ss
        WHERE ss.id = (
            SELECT MAX(ss2.id)
            FROM StoreSubscription ss2
            WHERE ss2.store.id = :storeId
              AND ss2.status IN :statuses
        )
    """)
    Optional<StoreSubscription> findLatestSubscriptionForUpdate(
            @Param("storeId") Long storeId,
            @Param("statuses") List<SubscriptionStatus> statuses
    );

    // Find subscription by ID and lock it.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ss
        FROM StoreSubscription ss
        WHERE ss.id = :subscriptionId
          AND ss.store.id = :storeId
    """)
    Optional<StoreSubscription> findByIdAndStoreIdForUpdate(
            @Param("subscriptionId") Long subscriptionId,
            @Param("storeId") Long storeId
    );
}
