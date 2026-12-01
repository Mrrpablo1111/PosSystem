package com.sh.sh.pos.system.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductOptionCreateRequest(

        @NotNull(message = "Product ID is required")
        Long productId,

        @NotBlank(message = "Option name is required")
        @Size(max = 100, message = "Option name cannot exceed 100 characters")
        String name

) {
}
