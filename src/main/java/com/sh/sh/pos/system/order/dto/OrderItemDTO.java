package com.sh.sh.pos.system.order.dto;


import java.math.BigDecimal;

import com.sh.sh.pos.system.product.dto.response.ProductDTO;

import lombok.Builder;
import lombok.Data;


public record OrderItemDTO(
		Long id,
		Long productId,
		Integer quantity,
		BigDecimal unitPrice,
		BigDecimal lineTotal,
		ProductDTO product
) {
}
  