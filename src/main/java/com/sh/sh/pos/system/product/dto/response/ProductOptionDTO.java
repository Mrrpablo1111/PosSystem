package com.sh.sh.pos.system.product.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Data;

public record ProductOptionDTO(
        Long id,
        Long productId,
        String name,
        List<ProductOptionValueDTO> values
) {
}