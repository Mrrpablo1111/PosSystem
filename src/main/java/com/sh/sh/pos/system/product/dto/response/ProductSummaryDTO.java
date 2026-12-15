package com.sh.sh.pos.system.product.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ProductSummaryDTO {
    private Long id;

    private String name;

    private String sku;

    private String barcode;

    private BigDecimal mrp;

    private BigDecimal sellingPrice;

    private String brand;

    private String unit;

    private String image;

    private String categoryName;

    private Boolean active;
}
