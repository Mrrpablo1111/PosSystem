package com.sh.sh.pos.system.shiftreport.mapper;

import com.sh.sh.pos.system.branch.mapper.BranchMapper;
import com.sh.sh.pos.system.order.dto.OrderDTO;
import com.sh.sh.pos.system.order.model.Order;
import com.sh.sh.pos.system.product.dto.response.ProductDTO;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.refund.dto.RefundDTO;
import com.sh.sh.pos.system.refund.model.Refund;
import com.sh.sh.pos.system.user.mapper.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.sh.sh.pos.system.shiftreport.model.ShiftReport;

import com.sh.sh.pos.system.shiftreport.dto.response.ShiftReportDTO;

@Mapper(
		componentModel = "spring",
		uses = {
				UserMapper.class,
				BranchMapper.class
		},
		unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ShiftReportMapper {

	// Basic ShiftReport mapping.
	@Mapping(target = "cashier", source = "cashier")
	@Mapping(target = "branch", source = "branch")
	@Mapping(target = "paymentSummaries", ignore = true)
	@Mapping(target = "topSellingProducts", ignore = true)
	@Mapping(target = "recentOrders", ignore = true)
	@Mapping(target = "refunds", ignore = true)
	ShiftReportDTO toDTO(ShiftReport report);

	// Product mapping.
	ProductDTO toProductDTO(Product product);

	// Order mapping.
	OrderDTO toOrderDTO(Order order);

	// Refund mapping.
	RefundDTO toRefundDTO(Refund refund);
}