package com.sh.sh.pos.system.order.model;

import java.math.BigDecimal;

import com.sh.sh.pos.system.product.model.Product;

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
		name = "order_items",
		indexes = {
				@Index(name = "idx_order_items_order", columnList = "order_id"),
				@Index(name = "idx_order_items_product", columnList = "product_id")
		}
)
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Integer quantity;

	@Column(name = "unit_price", precision = 19, scale = 4, nullable = false)
	private BigDecimal unitPrice;

	@Column(name = "line_total", precision = 19, scale = 4, nullable = false)
	private BigDecimal lineTotal;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;
}
