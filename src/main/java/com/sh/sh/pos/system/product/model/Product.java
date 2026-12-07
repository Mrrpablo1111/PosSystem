package com.sh.sh.pos.system.product.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.sh.sh.pos.system.domain.UnitType;
import com.sh.sh.pos.system.category.model.Category;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.supplier.model.Supplier;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(
		name = "products",
		uniqueConstraints = {
				@UniqueConstraint(
						name = "uk_products_store_sku",
						columnNames = {"store_id", "sku"}
				),
				@UniqueConstraint(
						name = "uk_products_store_barcode",
						columnNames = {"store_id", "barcode"}
				)
		},
		indexes = {
				@Index(
						name = "idx_products_store_name",
						columnList = "store_id, name"
				),
				@Index(
						name = "idx_products_store_active",
						columnList = "store_id, active"
				)
		}
)
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true)
	private String sku;

	private String description;

	@Column(nullable = false, precision = 19, scale = 4)
	private BigDecimal mrp;

	@Enumerated(EnumType.STRING)
	@Column(name = "unit", nullable = false)
	private UnitType unit;

	@Column(nullable = false, precision = 19, scale = 4)
	private BigDecimal costPrice;

	@Column(nullable = false, precision = 19, scale = 4)
	private BigDecimal sellingPrice;

	@Column(unique = true)
	private String barcode;

	private String brand;

	private String image;

	@Column(nullable = false)
	@Builder.Default
	private Boolean active = true;

	@Column(name = "deactivated_at")
	private LocalDateTime deactivatedAt;

	@Column(name = "deactivated_by")
	private Long deactivatedBy;

	private Double weight;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "supplier_id")
	private Supplier supplier;

	@Column(nullable = false)
	private Integer defaultReorderLevel;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id")
	private Category category;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "store_id", nullable = false)
	private Store store;

	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

	@Builder.Default
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ProductOption> options = new ArrayList<>();

	@Builder.Default
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ProductVariant> variants = new ArrayList<>();

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();

	}

	@PreUpdate
	protected void onUpdated() {
		updatedAt = LocalDateTime.now();
	}

}
