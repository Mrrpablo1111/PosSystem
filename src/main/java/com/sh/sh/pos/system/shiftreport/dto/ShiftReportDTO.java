package com.sh.sh.pos.system.shiftreport.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.payment.model.PaymentSummary;
import com.sh.sh.pos.system.branch.dto.BranchDTO;
import com.sh.sh.pos.system.order.dto.OrderDTO;
import com.sh.sh.pos.system.product.dto.response.ProductDTO;
import com.sh.sh.pos.system.refund.dto.RefundDTO;
import com.sh.sh.pos.system.user.dto.UserDTO;

import lombok.AllArgsConstructor;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class ShiftReportDTO {

	private Long id;
	private LocalDateTime shiftStart;
	private LocalDateTime shiftEnd;
	private BigDecimal totalSales;
	private BigDecimal totalRefunds;
	private BigDecimal netSale;
	private int totalOrder;
	private UserDTO cashier;
	private Long cashierId;
	private Long branchId;
	private BranchDTO branch;
	private BigDecimal openingCash;

	private BigDecimal closingCash;

	private BigDecimal expectedCash;

	private BigDecimal cashDifference;
	private List<PaymentSummary> paymentSummaries;
	private List<ProductDTO> topSellingProducts;
	private List<OrderDTO> recentOrders;
	private List<RefundDTO> refunds;

}
