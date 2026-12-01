package com.sh.sh.pos.system.product.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductOptionDTO {
    private Long id;

    private Long productId;

    private String name; // Size, Color, Material

    private List<ProductOptionValueDTO> values;
}
