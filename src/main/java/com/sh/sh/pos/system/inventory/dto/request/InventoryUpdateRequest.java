package com.sh.sh.pos.system.inventory.dto.request;

import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryUpdateRequest {

    @PositiveOrZero
    private Integer reorderLevel;

    @PositiveOrZero
    private Integer lowStockAlert;
}
