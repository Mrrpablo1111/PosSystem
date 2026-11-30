package com.sh.sh.pos.system.inventory.dto.response;



import java.time.LocalDateTime;

import com.sh.sh.pos.system.branch.dto.BranchDTO;
import com.sh.sh.pos.system.product.dto.response.ProductDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor      // REQUIRED — without it Jackson cannot deserialize
@AllArgsConstructor     // @RequestBody InventoryDTO and POST/PUT fail
public class InventoryDTO {

    private Long id;

    private Long branchId;
    private String branchName;


    private Long productId;
    private String productName;


    // ── Warehouse + variant scope ─────────────────────────────────────────
    private Long warehouseId;
    private String warehouseName;
    private Long variantId;
    private String variantName;

    private Integer quantity;
    private Integer reservedQuantity;
    private Integer availableQuantity;

    private Integer reorderLevel;
    private Integer lowStockAlert;
    private boolean lowStock;

    private Long version;

    private LocalDateTime lastUpdate;

    /** Optional — shown on manual adjustments, stored in the transaction ledger */
    private String adjustmentNote;
}
