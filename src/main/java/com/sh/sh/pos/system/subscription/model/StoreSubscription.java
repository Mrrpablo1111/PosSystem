
package com.sh.sh.pos.system.subscription.model;

import java.time.LocalDateTime;

import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.subscription.domain.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "store_subscriptions",
        indexes = {
                @Index(
                        name = "idx_store_subscription_store_status",
                        columnList = "store_id,status"
                ),
                @Index(
                        name = "idx_store_subscription_store_created",
                        columnList = "store_id,created_at"
                ),
                @Index(
                        name = "idx_store_subscription_plan",
                        columnList = "subscription_plan_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoreSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "store_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_store_subscription_store")
    )
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "subscription_plan_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_store_subscription_plan")
    )
    private SubscriptionPlan subscriptionPlan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SubscriptionStatus status;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime trialEndDate;

    // Purchased limit snapshot. NULL means unlimited.
    private Integer maxBranches;
    private Integer maxStaff;
    private Integer maxProducts;
    private Integer maxWarehouses;
    private Integer maxMonthlyTransactions;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = SubscriptionStatus.PENDING_PAYMENT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
