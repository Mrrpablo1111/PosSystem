
package com.sh.sh.pos.system.inventory.adjustment.model;

import com.sh.sh.pos.system.domain.InventoryAdjustmentStatus;
import com.sh.sh.pos.system.inventory.model.Inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Table(
        name = "inventory_adjustment_lines",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_adjustment_inventory",
                        columnNames = {"adjustment_id", "inventory_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_adjustment_line_inventory",
                        columnList = "inventory_id"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryAdjustmentLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adjustment_id", nullable = false)
    private InventoryAdjustment adjustment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", nullable = false, updatable = false)
    private Inventory inventory;

    @Column(name = "system_quantity", nullable = false)
    private Integer systemQuantity;

    @Column(name = "counted_quantity", nullable = false)
    private Integer countedQuantity;

    @Column(name = "adjustment_quantity", nullable = false)
    private Integer adjustmentQuantity;

    @Column(name = "line_reason", length = 500)
    private String lineReason;

    public InventoryAdjustmentLine(
            Inventory inventory,
            Integer systemQuantity,
            Integer countedQuantity,
            String lineReason
    ) {
        if (inventory == null) {
            throw new IllegalArgumentException(
                    "Inventory is required"
            );
        }

        if (systemQuantity == null || systemQuantity < 0) {
            throw new IllegalArgumentException(
                    "System quantity cannot be negative"
            );
        }

        if (countedQuantity == null || countedQuantity < 0) {
            throw new IllegalArgumentException(
                    "Counted quantity cannot be negative"
            );
        }

        this.inventory = inventory;
        this.systemQuantity = systemQuantity;
        this.countedQuantity = countedQuantity;
        this.adjustmentQuantity = Math.subtractExact(
                countedQuantity,
                systemQuantity
        );
        this.lineReason = lineReason;
    }

    void setAdjustment(InventoryAdjustment adjustment) {
        this.adjustment = adjustment;
    }

    public void updateCount(
            Integer newCountedQuantity,
            String newLineReason
    ) {
        if (adjustment == null
                || adjustment.getStatus()
                != InventoryAdjustmentStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft adjustment lines can be modified"
            );
        }

        if (newCountedQuantity == null || newCountedQuantity < 0) {
            throw new IllegalArgumentException(
                    "Counted quantity cannot be negative"
            );
        }

        this.countedQuantity = newCountedQuantity;
        this.adjustmentQuantity = Math.subtractExact(
                newCountedQuantity,
                this.systemQuantity
        );
        this.lineReason = newLineReason;
    }
}
