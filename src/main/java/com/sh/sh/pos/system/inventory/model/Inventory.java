package com.sh.sh.pos.system.inventory.model;

import java.time.LocalDateTime;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.warehouse.model.Warehouse;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@Builder
@NoArgsConstructor        
@AllArgsConstructor
@Table(
        name = "inventories",
        indexes = {
                @Index(
                        name = "idx_inventory_branch_product",
                        columnList = "branch_id, product_id"
                ),
                @Index(
                        name = "idx_inventory_warehouse",
                        columnList = "warehouse_id"
                )
        }
)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // was AUTO — same fix you applied elsewhere
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private ProductVariant productVariant;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 0;

    @Builder.Default
    @Column(nullable = false)
    private Boolean lowStockAlert = true;

    private LocalDateTime lastUpdate;

    @Column(nullable = false)
    @Builder.Default
    private Integer reservedQuantity = 0;

    @Version
    @Column(nullable = false)
    private Long version;

    /**
     * @Builder.Default matters: rows created by the goods-receipt
     * find-or-create path don't set this, and the column is NOT NULL —
     * without the default every first receipt of a new product would fail.
     */
    @NotNull
    @Column(nullable = false)
    @Builder.Default
    private Integer reorderLevel = 0;

    @Transient
    public Integer getAvailableQuantity() {
        return quantity - reservedQuantity;
    }

    @Transient
    public boolean isLowStock() {
        return getAvailableQuantity() <= reorderLevel;
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdate = LocalDateTime.now();
    }
}