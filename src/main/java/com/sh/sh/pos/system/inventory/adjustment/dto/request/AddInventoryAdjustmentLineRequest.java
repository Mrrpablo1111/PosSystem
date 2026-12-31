package com.sh.sh.pos.system.inventory.adjustment.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddInventoryAdjustmentLineRequest {

    @NotNull(message = "Inventory ID is required")
    private Long inventoryId;

    @NotNull(message = "Counted quantity is required")
    @PositiveOrZero(message = "Counted quantity cannot be negative")
    private Integer countedQuantity;

    @Size(max = 500, message = "Line reason cannot exceed 500 characters")
    private String lineReason;
}