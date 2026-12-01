package com.sh.sh.pos.system.product.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "product_options",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_product_option_name",
                        columnNames = {"product_id", "name"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_product_options_product",
                        columnList = "product_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ProductOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @OneToMany(
            mappedBy = "option",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("id ASC")
    private List<ProductOptionValue> values = new ArrayList<>();

    public void addValue(ProductOptionValue value) {
        values.add(value);
        value.setOption(this);
    }

    public void removeValue(ProductOptionValue value) {
        values.remove(value);
        value.setOption(null);
    }
}