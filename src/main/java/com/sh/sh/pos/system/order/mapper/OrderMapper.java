package com.sh.sh.pos.system.order.mapper;

import com.sh.sh.pos.system.user.mapper.UserMapper;
import com.sh.sh.pos.system.order.model.Order;
import com.sh.sh.pos.system.order.dto.OrderDTO;

public class OrderMapper {
	private OrderMapper() {}
	public static OrderDTO toDTO(Order order) {
		return OrderDTO.builder()
				.id(order.getId())
				.totalAmount(order.getTotalAmount())
				.branchId(order.getBranch().getId())
				.cashier(UserMapper.toDTO(order.getCashier()))
				.customer(order.getCustomer())
				.paymentType(order.getPaymentType())
				.createdAt(order.getCreatedAt())
				.items(order.getItems().stream().map(OrderItemMapper::toDTO)
						.toList())
				.build();
	}

}
 