
package com.sh.sh.pos.system.order.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.customer.model.Customer;
import com.sh.sh.pos.system.domain.OrderStatus;
import com.sh.sh.pos.system.domain.PaymentType;
import com.sh.sh.pos.system.user.model.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
		name = "orders",
		indexes = {
				@Index(
						name = "idx_orders_branch_created_id",
						columnList = "branch_id, created_at, id"
				),
				@Index(
						name = "idx_orders_cashier_created",
						columnList = "cashier_id, created_at"
				),
				@Index(
						name = "idx_orders_customer_created",
						columnList = "customer_id, created_at"
				)
		},
		uniqueConstraints = {
				@UniqueConstraint(
						name = "uk_orders_receipt_number",
						columnNames = "receipt_number"
				)
		}
)
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "total_amount", precision = 19, scale = 4, nullable = false)
	private BigDecimal totalAmount;

	@Column(name = "tax_amount", precision = 19, scale = 4, nullable = false)
	private BigDecimal taxAmount;

	@Column(name = "discount_amount", precision = 19, scale = 4, nullable = false)
	private BigDecimal discountAmount;

	@Column(name = "grand_total", precision = 19, scale = 4, nullable = false)
	private BigDecimal grandTotal;

	@Column(
			name = "receipt_number",
			nullable = false,
			updatable = false,
			length = 50
	)
	private String receiptNumber;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "branch_id", nullable = false)
	private Branch branch;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cashier_id", nullable = false)
	private User cashier;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id")
	private Customer customer;

	@Enumerated(EnumType.STRING)
	@Column(name = "payment_type", nullable = false, length = 30)
	private PaymentType paymentType;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 30)
	private OrderStatus status = OrderStatus.COMPLETED;

	@Builder.Default
	@OneToMany(
			mappedBy = "order",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
	private List<OrderItem> items = new ArrayList<>();

	@PrePersist
	protected void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}

		if (status == null) {
			status = OrderStatus.COMPLETED;
		}
	}

	public void addItem(OrderItem item) {
		if (item == null) {
			throw new IllegalArgumentException("Order item cannot be null");
		}

		items.add(item);
		item.setOrder(this);
	}

	public void removeItem(OrderItem item) {
		if (item == null) {
			return;
		}

		items.remove(item);
		item.setOrder(null);
	}
}
