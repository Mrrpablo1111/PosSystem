package com.sh.sh.pos.system.shiftreport.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class StartShiftRequest {
    @NotNull(message = "Branch ID is required")
    private Long branchId;

    @NotNull(message = "Opening cash is required")
    @PositiveOrZero(message = "Opening cash cannot be negative")
    private BigDecimal openingCash;
}
