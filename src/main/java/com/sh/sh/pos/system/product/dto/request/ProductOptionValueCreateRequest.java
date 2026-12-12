package com.sh.sh.pos.system.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductOptionValueCreateRequest(

        @NotBlank(message = "Option value is required")
        @Size(max = 100, message = "Option value cannot exceed 100 characters")
        String value

) {
}