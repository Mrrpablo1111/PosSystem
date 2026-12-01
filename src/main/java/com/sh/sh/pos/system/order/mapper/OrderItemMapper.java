package com.sh.sh.pos.system.order.mapper;


import com.sh.sh.pos.system.order.dto.OrderItemDTO;
import com.sh.sh.pos.system.order.model.OrderItem;
import com.sh.sh.pos.system.product.mapper.ProductMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
		componentModel = "spring",
		uses =  ProductMapper.class
)
public interface OrderItemMapper {

	@Mapping(source = "product.id", target = "productId")
	OrderItemDTO toDTO(OrderItem item);

}
