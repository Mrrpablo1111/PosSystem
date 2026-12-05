package com.sh.sh.pos.system.product.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductUpdateRequestDTO {

    @Size(min = 1, max = 255)
    private String name;

    private String description;

    @Size(min = 1, max = 100)
    private String sku;

    @Size(min = 1, max = 100)
    private String barcode;

    @DecimalMin("0.0")
    private BigDecimal sellingPrice;

    @DecimalMin("0.0")
    private BigDecimal costPrice;

    @DecimalMin("0.0")
    private BigDecimal mrp;

    private String unit;

    private String image;

    private Long categoryId;

    private Long supplierId;

    private String brand;

    @Min(0)
    private Integer defaultReorderLevel;

    private Boolean active;

    @DecimalMin("0.0")
    private Double weight;

}
