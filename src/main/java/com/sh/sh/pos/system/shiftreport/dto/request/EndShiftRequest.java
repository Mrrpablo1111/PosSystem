package com.sh.sh.pos.system.shiftreport.dto.request;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class EndShiftRequest {
    @NotNull(message = "Closing cash is required")
    @PositiveOrZero(message = "Closing cash cannot be negative")
    private BigDecimal closingCash;
}
