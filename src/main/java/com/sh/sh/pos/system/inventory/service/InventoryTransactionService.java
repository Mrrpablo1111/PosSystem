package com.sh.sh.pos.system.inventory.service;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;

import com.sh.sh.pos.system.domain.MovementType;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.model.InventoryTransaction;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.inventory.dto.response.InventoryTransactionDTO;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;

/**
 * Two layers, same split rationale as InventoryService:
 *
 *  1. WRITE — recordTransaction(). Entity in, entity out. Called only by
 *     the business modules that cause a transaction (GoodsReceiptService,
 *     future Sale/Adjustment/Transfer services) inside their own
 *     @Transactional method — never over HTTP. This is what keeps the
 *     ledger trustworthy, per InventoryTransactionController's own
 *     read-only design comment.
 *
 *  2. READ — everything InventoryTransactionController calls. DTO out,
 *     paginated where the controller expects pagination.
 *
 * No update/delete method exists on either layer — the ledger is
 * append-only by omission, not by convention.
 */
public interface InventoryTransactionService {

    // ── Write (internal callers only) ───────────────────────────────────
    InventoryTransaction recordTransaction(
            Inventory inventory,
            int quantityDelta,
            MovementType type,
            BigDecimal unitCost,
            String referenceType,
            Long referenceId,
            Long referenceLineId,
            User performedBy,
            String reason);

    // ── Read (InventoryTransactionController) ───────────────────────────
    Page<InventoryTransactionDTO> getAll(int page, int size) throws AccessDeniedException;

    InventoryTransactionDTO getById(Long id) throws AccessDeniedException;

    List<InventoryTransactionDTO> getByProduct(Long productId) throws AccessDeniedException;

    List<InventoryTransactionDTO> getByWarehouse(Long warehouseId) throws AccessDeniedException;

    List<InventoryTransactionDTO> getByProductAndWarehouse(Long productId, Long warehouseId) throws AccessDeniedException;

    /** e.g. referenceType="GOODS_RECEIPT", referenceId=42 — the full
     *  movement trail for one source document. */
    List<InventoryTransactionDTO> getByReference(String referenceType, Long referenceId) throws AccessDeniedException;

    List<InventoryTransactionDTO> getByDateRange(LocalDate from, LocalDate to) throws AccessDeniedException;

    /** Sum of all signed quantities for one item — an audit check that
     *  should always equal the Inventory table's current quantity. If it
     *  doesn't, something wrote to Inventory without going through the
     *  transaction ledger (a bug worth finding). */
    Long getNetQuantity(Long productId, Long variantId, Long warehouseId) throws AccessDeniedException;

}
