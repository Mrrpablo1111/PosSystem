package com.sh.sh.pos.system.inventory.adjustment.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InventoryAdjustmentLineResponse {

    private Long id;

    private Long inventoryId;

    private Long productId;
    private String productName;
    private String sku;

    private Long variantId;
    private String variantName;

    private Long warehouseId;

    private Integer systemQuantity;
    private Integer countedQuantity;
    private Integer adjustmentQuantity;

    private String lineReason;
}