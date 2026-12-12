package com.sh.sh.pos.system.product.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GenerateVariantsRequestDTO {

    @NotEmpty(message = "At least one option is required")
    @Size(max = 20, message = "You cannot select more than 20 options")
    private List<@NotNull(message = "Option ID cannot be null")
    @Positive(message = "Option ID must be positive") Long> optionIds;
}
