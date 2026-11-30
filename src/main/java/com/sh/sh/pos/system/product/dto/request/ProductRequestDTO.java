package com.sh.sh.pos.system.product.dto.request;

import com.sh.sh.pos.system.domain.UnitType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ProductRequestDTO {
    @NotBlank(message = "Product name is required")
    @Size(max = 150)
    private String name;

    @Size(max = 100)
    private String sku;

    private String description;

    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Selling price must be greater than zero")
    private BigDecimal sellingPrice;

    @DecimalMin(value = "0.0")
    private BigDecimal mrp;

    @DecimalMin(value = "0.0")
    private BigDecimal costPrice;

    @NotNull(message = "Unit is required")
    private UnitType unit;

    @Size(max = 100)
    private String barcode;

    @Valid
    private List<ProductOptionRequestDTO> options;
}
