package com.sh.sh.pos.system.order.mapper;

import com.sh.sh.pos.system.product.mapper.ProductMapper;
import com.sh.sh.pos.system.order.model.OrderItem;
import com.sh.sh.pos.system.order.dto.OrderItemDTO;

public class OrderItemMapper {
	private OrderItemMapper() {}
	public static OrderItemDTO toDTO(OrderItem item) {
		
		if(item == null) return null;
		
		return OrderItemDTO.builder()
				.id(item.getId())
				.productId(item.getProduct().getId())
				.quantity(item.getQuantity())
				.price(item.getPrice())
				.product(ProductMapper.toDTO(item.getProduct()))
				.build();
		
		
	}

}
