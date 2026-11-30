package com.sh.sh.pos.system.product.dto.request;

import com.sh.sh.pos.system.product.dto.response.ProductOptionValueDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ProductOptionRequestDTO {

    @NotBlank(message = "Option name is required")
    @Size(max = 100, message = "Option name must not exceed 100 characters")
    private String name;

    @NotEmpty(message = "At least one option value is required")
    @Valid
    private List<ProductOptionValueRequestDTO> values;
}
