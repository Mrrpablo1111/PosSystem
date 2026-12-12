package com.sh.sh.pos.system.product.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class ProductVariantValueRequestDTO {
    @NotEmpty(message = "At least one option value is required")
    private List<
                @NotNull(message = "Option value ID cannot be null")
                @Positive(message = "Option value ID must be positive")
                        Long
                > optionValueIds;
}
