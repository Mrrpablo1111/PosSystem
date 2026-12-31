package com.sh.sh.pos.system.inventory.service;

import java.util.List;
import java.util.Optional;

import com.sh.sh.pos.system.inventory.dto.request.InventoryCreateRequest;
import com.sh.sh.pos.system.inventory.dto.request.InventoryUpdateRequest;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.dto.response.InventoryDTO;
import com.sh.sh.pos.system.inventory.service.command.StockMovementCommand;
import org.springframework.security.access.AccessDeniedException;

/**
 * Two layers on one interface, deliberately:
 *
 *  1. CRUD (createInventory/updateInventory/deleteInventory/getX) — DTO in,
 *     DTO out. Used by InventoryController for admin-facing management
 *     (e.g. manually creating an inventory row, editing reorder level via
 *     a form). Matches your existing controller exactly.
 *
 *  2. Quantity mutators (increaseStock/decreaseStock/reserveStock/...) —
 *     entity in, entity out. Used by GoodsReceiptService, TransferService,
 *     InventoryAdjustmentService — internal business-logic callers that
 *     need the real entity (to read .getBranch()/.getProduct() for
 *     movement/transaction logging) and must never round-trip through a
 *     DTO just to get it back as an entity again.
 *
 * This service must never import PurchaseOrder, GoodsReceipt, or any
 * document-level entity — callers pass a plain int delta, never a
 * reference to the source document.
 */
public interface InventoryService {

    // =====================================================
    // 1. INVENTORY MANAGEMENT (Controller-facing)
    // =====================================================

    InventoryDTO createInventory(InventoryCreateRequest request);

    InventoryDTO updateInventory(
            Long inventoryId,
            InventoryUpdateRequest request
    );

    InventoryDTO getInventoryById(Long inventoryId);

    List<InventoryDTO> getInventoryByProductId(Long productId) throws AccessDeniedException;

    List<InventoryDTO> getInventoryByBranch(Long branchId);

    List<InventoryDTO> getInventoryByWarehouse(Long warehouseId);

    List<InventoryDTO> getLowStockByBranch(Long branchId);


    // =====================================================
    // 2. INVENTORY LOOKUP (Internal business services)
    // =====================================================

    Optional<Inventory> findInventory(
            Long productId,
            Long variantId,
            Long warehouseId
    );

    Inventory findOrCreateInventory(
            Long productId,
            Long variantId,
            Long warehouseId,
            Long branchId
    );


    // =====================================================
    // 3. PHYSICAL STOCK MOVEMENTS
    // =====================================================

    Inventory increaseStock(StockMovementCommand command);

    Inventory decreaseStock(StockMovementCommand command);

    Inventory fulfillReservedStock(StockMovementCommand command);


    // =====================================================
    // 4. STOCK RESERVATION MANAGEMENT
    // =====================================================

    Inventory reserveStock(Long inventoryId, int quantity);

    Inventory releaseReservedStock(Long inventoryId, int quantity);


    // =====================================================
    // 5. STOCK QUERY
    // =====================================================

    int getAvailableQuantity(Long inventoryId);
}
