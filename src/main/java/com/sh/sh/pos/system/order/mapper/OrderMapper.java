package com.sh.sh.pos.system.order.mapper;


import com.sh.sh.pos.system.order.dto.OrderDTO;
import com.sh.sh.pos.system.order.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
		componentModel = "spring",
		uses = OrderItemMapper.class
)

public interface OrderMapper {

	@Mapping(source = "branch.id", target = "branchId")
	@Mapping(source = "cashier.id", target = "cashierId")
	@Mapping(source = "customer.id", target = "customerId")
	OrderDTO toDTO(Order order);

}
 