package com.sh.sh.pos.system.product.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductVariantUpdateRequestDTO {
    @Size(max = 150, message = "Variant name must not exceed 150 characters")
    private String name;

    @Size(max = 100, message = "SKU must not exceed 100 characters")
    private String sku;

    @Size(max = 100, message = "Barcode must not exceed 100 characters")
    private String barcode;

    @DecimalMin(value = "0.0", message = "Cost price cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Cost price must have at most 2 decimal places")
    private BigDecimal costPrice;

    @DecimalMin(value = "0.0", message = "Selling price cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Selling price must have at most 2 decimal places")
    private BigDecimal sellingPrice;

    private Boolean active;
}