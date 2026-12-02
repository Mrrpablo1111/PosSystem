package com.sh.sh.pos.system.product.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
        name = "product_variant_values",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_variant_option_value",
                        columnNames = {"variant_id", "option_value_id"}
                )
        },
        indexes = {
                @Index(name = "idx_variant_value_variant", columnList = "variant_id"),
                @Index(name = "idx_variant_value_option", columnList = "option_value_id")
        }
)
public class ProductVariantValue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "option_value_id", nullable = false)
    private ProductOptionValue optionValue;

}
