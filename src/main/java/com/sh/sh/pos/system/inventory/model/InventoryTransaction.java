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
import org.hibernate.annotations.Check;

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
                @Index(
                        name = "idx_invtxn_product",
                        columnList = "product_id"
                ),
                @Index(
                        name = "idx_invtxn_warehouse",
                        columnList = "warehouse_id"
                ),
                @Index(
                        name = "idx_invtxn_branch",
                        columnList = "branch_id"
                ),
                @Index(
                        name = "idx_invtxn_reference",
                        columnList = "reference_type, reference_id"
                ),
                @Index(
                        name = "idx_invtxn_reference_line",
                        columnList = "reference_type, reference_line_id"
                ),
                @Index(
                        name = "idx_invtxn_created",
                        columnList = "created_at"
                )
        }
)
@Check(
        name = "chk_invtxn_quantity_nonzero",
        constraints = "quantity <> 0"
)
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class InventoryTransaction {

    public static final String REF_GOODS_RECEIPT = "GOODS_RECEIPT";
    public static final String REF_SALE = "SALE";
    public static final String REF_SALE_RETURN = "SALE_RETURN";
    public static final String REF_ADJUSTMENT = "ADJUSTMENT";
    public static final String REF_TRANSFER = "TRANSFER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id", updatable = false)
    private ProductVariant productVariant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false, updatable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false, updatable = false)
    private Warehouse warehouse;

    /**
     * Positive = stock in.
     * Negative = stock out.
     */
    @Column(nullable = false, updatable = false)
    private Integer quantity;

    /**
     * Cost per unit at the time of movement.
     */
    @Column(
            name = "unit_cost",
            precision = 19,
            scale = 4,
            updatable = false
    )
    private BigDecimal unitCost;

    /**
     * Source document type.
     * Example: GOODS_RECEIPT, SALE, ADJUSTMENT.
     */
    @Column(
            name = "reference_type",
            nullable = false,
            length = 30,
            updatable = false
    )
    private String referenceType;

    /**
     * Source document ID.
     * Example: GoodsReceipt ID or Sale ID.
     */
    @Column(
            name = "reference_id",
            nullable = false,
            updatable = false
    )
    private Long referenceId;

    /**
     * Source document line ID.
     * Example: GoodsReceiptItem ID or SaleItem ID.
     */
    @Column(
            name = "reference_line_id",
            updatable = false
    )
    private Long referenceLineId;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30,
            updatable = false
    )
    private MovementType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by", updatable = false)
    private User performedBy;

    @Column(length = 500, updatable = false)
    private String note;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        validateMovement();

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    private void validateMovement() {

        if (product == null) {
            throw new IllegalStateException(
                    "Inventory transaction product is required"
            );
        }

        if (branch == null) {
            throw new IllegalStateException(
                    "Inventory transaction branch is required"
            );
        }

        if (warehouse == null) {
            throw new IllegalStateException(
                    "Inventory transaction warehouse is required"
            );
        }

        if (quantity == null || quantity == 0) {
            throw new IllegalStateException(
                    "Inventory transaction quantity must not be zero"
            );
        }

        if (referenceType == null || referenceType.isBlank()) {
            throw new IllegalStateException(
                    "Inventory transaction reference type is required"
            );
        }

        if (referenceId == null) {
            throw new IllegalStateException(
                    "Inventory transaction reference ID is required"
            );
        }

        if (type == null) {
            throw new IllegalStateException(
                    "Inventory transaction movement type is required"
            );
        }

        if (unitCost != null && unitCost.signum() < 0) {
            throw new IllegalStateException(
                    "Inventory transaction unit cost cannot be negative"
            );
        }

        if (productVariant != null
                && !productVariant.getProduct().getId()
                .equals(product.getId())) {
            throw new IllegalStateException(
                    "Product variant does not belong to the product"
            );
        }

        if (!warehouse.getBranch().getId().equals(branch.getId())) {
            throw new IllegalStateException(
                    "Warehouse does not belong to the specified branch"
            );
        }
    }

    @Builder
    private InventoryTransaction(
            Product product,
            ProductVariant productVariant,
            Branch branch,
            Warehouse warehouse,
            Integer quantity,
            BigDecimal unitCost,
            String referenceType,
            Long referenceId,
            Long referenceLineId,
            MovementType type,
            User performedBy,
            String note
    ) {
        this.product = product;
        this.productVariant = productVariant;
        this.branch = branch;
        this.warehouse = warehouse;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.referenceLineId = referenceLineId;
        this.type = type;
        this.performedBy = performedBy;
        this.note = note;
    }
}
