package com.sh.sh.pos.system.inventory.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCreateRequest {

    @NotNull
    private Long branchId;

    @NotNull
    private Long productId;

    @NotNull
    private Long warehouseId;
    private Long variantId;

    @NotNull
    @PositiveOrZero
    private Integer reorderLevel;

    @PositiveOrZero
    private Integer lowStockAlert;
}
