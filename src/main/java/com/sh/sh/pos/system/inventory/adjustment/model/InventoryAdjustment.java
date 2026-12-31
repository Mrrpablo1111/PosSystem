
package com.sh.sh.pos.system.inventory.adjustment.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.domain.InventoryAdjustmentStatus;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.warehouse.model.Warehouse;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Table(
        name = "inventory_adjustments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventory_adjustment_branch_number",
                        columnNames = {"branch_id", "adjustment_number"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_adjustment_branch_status",
                        columnList = "branch_id, status"
                ),
                @Index(
                        name = "idx_adjustment_warehouse",
                        columnList = "warehouse_id"
                ),
                @Index(
                        name = "idx_adjustment_created_at",
                        columnList = "created_at"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryAdjustment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "adjustment_number",
            nullable = false,
            length = 60
    )
    private String adjustmentNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false, updatable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false, updatable = false)
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InventoryAdjustmentStatus status;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(length = 1000)
    private String note;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false, updatable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_id")
    private User submittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posted_by_id")
    private User postedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rejected_by_id")
    private User rejectedBy;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Version
    @Column(nullable = false)
    private Long version;

    @OneToMany(
            mappedBy = "adjustment",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<InventoryAdjustmentLine> lines = new ArrayList<>();

    public InventoryAdjustment(
            String adjustmentNumber,
            Branch branch,
            Warehouse warehouse,
            String reason,
            String note,
            User createdBy
    ) {
        this.adjustmentNumber = adjustmentNumber;
        this.branch = branch;
        this.warehouse = warehouse;
        this.reason = reason;
        this.note = note;
        this.createdBy = createdBy;
        this.status = InventoryAdjustmentStatus.DRAFT;
    }

    public void addLine(InventoryAdjustmentLine line) {
        if (status != InventoryAdjustmentStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft adjustments can be modified"
            );
        }

        if (line == null || line.getInventory() == null) {
            throw new IllegalArgumentException(
                    "Adjustment line and inventory are required"
            );
        }

        if (line.getInventory().getId() == null) {
            throw new IllegalArgumentException(
                    "Inventory must be persisted before adding an adjustment line"
            );
        }

        if (!branch.getId().equals(line.getInventory().getBranch().getId())) {
            throw new IllegalArgumentException(
                    "Inventory does not belong to this adjustment branch"
            );
        }

        if (!warehouse.getId().equals(line.getInventory().getWarehouse().getId())) {
            throw new IllegalArgumentException(
                    "Inventory does not belong to this adjustment warehouse"
            );
        }

        boolean alreadyExists = lines.stream()
                .anyMatch(existing ->
                        existing.getInventory().getId()
                                .equals(line.getInventory().getId())
                );

        if (alreadyExists) {
            throw new IllegalStateException(
                    "This inventory already exists in the adjustment"
            );
        }

        line.setAdjustment(this);
        lines.add(line);
    }
    public void removeLine(InventoryAdjustmentLine line) {
        if (status != InventoryAdjustmentStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft adjustments can be modified"
            );
        }

        if (line == null || !lines.remove(line)) {
            throw new IllegalArgumentException(
                    "Adjustment line not found"
            );
        }

        line.setAdjustment(null);
    }

    public void updateDetails(String reason, String note) {
        if (status != InventoryAdjustmentStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft adjustments can be modified"
            );
        }

        this.reason = reason;
        this.note = note;
    }

    public void submit(User user) {
        requireStatus(InventoryAdjustmentStatus.DRAFT);

        if (user == null) {
            throw new IllegalArgumentException(
                    "Submitting user is required"
            );
        }

        if (lines.isEmpty()) {
            throw new IllegalStateException(
                    "An adjustment must contain at least one line"
            );
        }

        boolean hasZeroAdjustment = lines.stream()
                .anyMatch(line -> line.getAdjustmentQuantity() == 0);

        if (hasZeroAdjustment) {
            throw new IllegalStateException(
                    "Remove all zero-difference lines before submitting"
            );
        }

        this.status = InventoryAdjustmentStatus.SUBMITTED;
        this.submittedBy = user;
        this.submittedAt = LocalDateTime.now();
    }

    public void approve(User user) {
        requireStatus(InventoryAdjustmentStatus.SUBMITTED);

        if (user == null) {
            throw new IllegalArgumentException(
                    "Approving user is required"
            );
        }

        if (submittedBy != null
                && submittedBy.getId().equals(user.getId())) {
            throw new IllegalStateException(
                    "The user who submitted an adjustment cannot approve it"
            );
        }

        this.status = InventoryAdjustmentStatus.APPROVED;
        this.approvedBy = user;
        this.approvedAt = LocalDateTime.now();
    }

    public void post(User user) {
        requireStatus(InventoryAdjustmentStatus.APPROVED);

        this.status = InventoryAdjustmentStatus.POSTED;
        this.postedBy = user;
        this.postedAt = LocalDateTime.now();
    }

    public void reject(User user, String rejectionReason) {
        requireStatus(InventoryAdjustmentStatus.SUBMITTED);

        this.status = InventoryAdjustmentStatus.REJECTED;
        this.rejectedBy = user;
        this.rejectionReason = rejectionReason;
        this.rejectedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (status != InventoryAdjustmentStatus.DRAFT
                && status != InventoryAdjustmentStatus.SUBMITTED
                && status != InventoryAdjustmentStatus.REJECTED) {
            throw new IllegalStateException(
                    "This adjustment cannot be cancelled"
            );
        }

        this.status = InventoryAdjustmentStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
    }

    private void requireStatus(InventoryAdjustmentStatus expected) {
        if (status != expected) {
            throw new IllegalStateException(
                    "Adjustment must be " + expected
                            + " but current status is " + status
            );
        }
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = InventoryAdjustmentStatus.DRAFT;
        }
    }


}
