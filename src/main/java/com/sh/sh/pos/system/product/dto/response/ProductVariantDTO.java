package com.sh.sh.pos.system.product.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductVariantDTO {
    private Long id;

    private Long productId;

    private String name;
    private String sku;

    private String barcode;

    private BigDecimal costPrice;

    private BigDecimal sellingPrice;

    private Boolean active;

    private List<ProductVariantValueDTO> values;
}
