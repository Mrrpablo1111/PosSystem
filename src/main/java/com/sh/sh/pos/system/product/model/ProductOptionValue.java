package com.sh.sh.pos.system.product.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "product_option_values",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_product_option_value",
                        columnNames = {"option_id", "value"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_product_option_values_option",
                        columnList = "option_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ProductOptionValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String value;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "option_id", nullable = false)
    private ProductOption option;
}