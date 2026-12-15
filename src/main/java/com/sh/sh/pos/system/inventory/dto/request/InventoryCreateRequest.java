package com.sh.sh.pos.system.inventory.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
    @Positive
    private Long branchId;

    @NotNull
    @Positive
    private Long productId;

    @NotNull
    @Positive
    private Long warehouseId;

    @Positive
    private Long variantId;

    @NotNull
    @PositiveOrZero
    private Integer reorderLevel;

    @Builder.Default
    private Boolean lowStockAlert = true;
}
