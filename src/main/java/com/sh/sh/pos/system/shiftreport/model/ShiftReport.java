package com.sh.sh.pos.system.shiftreport.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.order.model.Order;
import com.sh.sh.pos.system.payment.model.PaymentSummary;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.refund.model.Refund;
import com.sh.sh.pos.system.user.model.User;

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
		name = "shift_reports",
		indexes = {
				@Index(name = "idx_shift_cashier", columnList = "cashier_id"),
				@Index(name = "idx_shift_branch", columnList = "branch_id"),
				@Index(name = "idx_shift_start", columnList = "shift_start")
		}
)

public class ShiftReport {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "shift_start", nullable = false, updatable = false)
	private LocalDateTime shiftStart;

	@Column(name = "shift_end")
	private LocalDateTime shiftEnd;

	@Builder.Default
	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal totalSales = BigDecimal.ZERO;

	@Builder.Default
	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal totalRefunds = BigDecimal.ZERO;

	@Builder.Default
	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal netSale = BigDecimal.ZERO;

	@Builder.Default
	@Column(nullable = false)
	private Integer totalOrder = 0;

	@Builder.Default
	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal openingCash = BigDecimal.ZERO;

	@Column(precision = 15, scale = 2)
	private BigDecimal closingCash;

	@Column(precision = 15, scale = 2)
	private BigDecimal expectedCash;

	@Column(precision = 15, scale = 2)
	private BigDecimal cashDifference;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cashier_id", nullable = false)
	private User cashier;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "branch_id", nullable = false)
	private Branch branch;

	@Version
	private Long version;

}
