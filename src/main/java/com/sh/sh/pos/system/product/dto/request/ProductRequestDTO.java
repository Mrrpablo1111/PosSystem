package com.sh.sh.pos.system.product.dto.request;

import com.sh.sh.pos.system.domain.UnitType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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

    @NotBlank(message = "SKU is required")
    @Size(max = 100)
    private String sku;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Selling price must be greater than zero")
    private BigDecimal sellingPrice;

    @NotNull(message = "MRP is required")
    @PositiveOrZero(message = "MRP cannot be negative")
    @DecimalMin(value = "0.0")
    private BigDecimal mrp;

    @NotNull(message = "Cost price is required")
    @PositiveOrZero(message = "Cost price cannot be negative")
    @DecimalMin(value = "0.0")
    private BigDecimal costPrice;

    @NotNull(message = "Unit is required")
    private UnitType unit;

    @Size(max = 100)
    private String barcode;

    @Size(max = 150)
    private String brand;

    private String image;

    @PositiveOrZero(message = "Default reorder level cannot be negative")
    private Integer defaultReorderLevel;

    @PositiveOrZero(message = "Weight cannot be negative")
    private Double weight;

    private Long categoryId;

    private Long supplierId;

    @Valid
    private List<ProductOptionRequestDTO> options;
}
