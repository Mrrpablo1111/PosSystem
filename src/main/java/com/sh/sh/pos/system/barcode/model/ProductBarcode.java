package com.sh.sh.pos.system.barcode.model;

import java.time.LocalDateTime;

import com.sh.sh.pos.system.domain.BarcodeFormat;
import com.sh.sh.pos.system.domain.BarcodeSource;

import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Barcode registry: a product (or one of its variants) can carry MANY
 * barcodes — the generated in-store EAN-13, the supplier's printed code,
 * a case/pack barcode, etc. The POS register resolves any of them to the
 * same sellable item via the lookup endpoint.
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "product_barcodes",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_product_barcodes_store_barcode",
                        columnNames = {"store_id","barcode"}
                )
        },
        indexes = {
                @Index(name = "idx_product_barcode_product", columnList = "product_id"),
                @Index(name = "idx_product_barcode_variant", columnList = "product_variant_id"),
                @Index(name = "idx_product_barcode_active", columnList = "store_id, active")
        }
)
public class ProductBarcode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Null for simple products; set when the barcode targets a variant. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private ProductVariant variant;

    @Column(nullable = false, length = 64)
    private String barcode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private BarcodeFormat format = BarcodeFormat.CODE_128;

    /** Origin/standard of this barcode. */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private BarcodeSource source = BarcodeSource.INTERNAL;

    /** Free note: "supplier box code", "6-pack", … */
    @Column(length = 120)
    private String note;

    /** The barcode printed on shelf labels for this item. */
    @Builder.Default
    @Column(name = "is_primary", nullable = false)
    private Boolean primary = false;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
