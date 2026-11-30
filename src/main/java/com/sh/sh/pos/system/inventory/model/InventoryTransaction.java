package com.sh.sh.pos.system.inventory.model;



import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.domain.MovementType;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.warehouse.model.Warehouse;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Immutable stock-movement ledger. One row per movement:
 * positive quantity = stock in, negative quantity = stock out.
 *
 * Rows are only ever INSERTED by business operations (goods receipt, sale,
 * return, adjustment, transfer) — never updated or deleted. Reversals are
 * new rows with the opposite sign referencing the same document.
 */
@Entity
@Table(
    name = "inventory_transactions",
    indexes = {
            @Index(name = "idx_invtxn_product", columnList = "product_id"),
            @Index(name = "idx_invtxn_warehouse", columnList = "warehouse_id"),
            @Index(name = "idx_invtxn_branch", columnList = "branch_id"),
            @Index(
                    name = "idx_invtxn_reference",
                    columnList = "reference_type, reference_id"
            ),
            @Index(name = "idx_invtxn_created", columnList = "created_at")
    }
)
@Getter
@NoArgsConstructor

public class InventoryTransaction {

    // Reference-type constants — keep in sync with every module that writes here
    public static final String REF_GOODS_RECEIPT = "GOODS_RECEIPT";
    public static final String REF_SALE          = "SALE";
    public static final String REF_SALE_RETURN   = "SALE_RETURN";
    public static final String REF_ADJUSTMENT    = "ADJUSTMENT";
    public static final String REF_TRANSFER      = "TRANSFER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private ProductVariant productVariant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false, updatable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false, updatable = false)
    private Warehouse warehouse;

    /** Positive = stock in, negative = stock out */
    @Column(nullable = false, updatable = false)
    private Integer quantity;

    /** Cost per unit at movement time — enables stock valuation reports */
    @Column(name = "unit_cost", precision = 19, scale = 4, updatable = false)
    private BigDecimal unitCost;

    /** Source document type, e.g. GOODS_RECEIPT / SALE / ADJUSTMENT */
    @Column(name = "reference_type", nullable = false, length = 30, updatable = false)
    private String referenceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, updatable = false)
    private MovementType type;

    /** Id of the source document (GRN id, order id, …) */
    @Column(name = "reference_id", updatable = false)
    private Long referenceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by", updatable = false)
    private User performedBy;

    @Column(length = 500, updatable = false)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Builder
    private InventoryTransaction(
            Product product,
            ProductVariant productVariant,
            Branch branch,
            Warehouse warehouse,
            Integer quantity,
            BigDecimal unitCost,
            MovementType type,
            String referenceType,
            Long referenceId,
            User performedBy,
            String note) {

        this.product = product;
        this.productVariant = productVariant;
        this.branch = branch;
        this.warehouse = warehouse;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.type = type;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.performedBy = performedBy;
        this.note = note;
    }
}
