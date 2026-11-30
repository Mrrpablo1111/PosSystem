package com.sh.sh.pos.system.product.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ProductVariantsRequestDTO {
    private String name;

    private String sku;

    private String barcode;

    private BigDecimal costPrice;

    private BigDecimal sellingPrice;

    @NotEmpty(message = "At least one option value is required")
    private List<@NotNull Long> optionValueIds;
}
