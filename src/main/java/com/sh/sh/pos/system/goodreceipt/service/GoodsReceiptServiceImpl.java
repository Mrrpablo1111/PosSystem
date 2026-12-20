package com.sh.sh.pos.system.goodreceipt.service;

import java.time.LocalDate;
import java.util.List;

import com.sh.sh.pos.system.domain.MovementType;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryValidationException;
import com.sh.sh.pos.system.inventory.service.InventoryTransactionService;
import com.sh.sh.pos.system.inventory.service.event.GoodsReceiptCompletedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.PurchaseOrderStatus;
import com.sh.sh.pos.system.enums.GoodsReceiptStatus;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.goodreceipt.mapper.GoodsReceiptMapper;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceiptItem;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.model.InventoryTransaction;
import com.sh.sh.pos.system.product.model.ProductBatch;
import com.sh.sh.pos.system.purchase.model.PurchaseOrder;
import com.sh.sh.pos.system.purchase.model.PurchaseOrderItem;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptCreateDTO;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptDTO;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptDashboardDTO;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptItemCreateDTO;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptResponseDTO;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptUpdateDTO;
import com.sh.sh.pos.system.goodreceipt.repository.GoodsReceiptRepository;
import com.sh.sh.pos.system.inventory.repository.InventoryRepository;
import com.sh.sh.pos.system.inventory.repository.InventoryTransactionRepository;
import com.sh.sh.pos.system.product.repository.ProductBatchRepository;
import com.sh.sh.pos.system.purchase.repository.PurchaseOrderItemRepository;
import com.sh.sh.pos.system.purchase.repository.PurchaseOrderRepository;
import com.sh.sh.pos.system.user.repository.UserRepository;
import com.sh.sh.pos.system.warehouse.repository.WarehouseRepository;
import com.sh.sh.pos.system.validator.GoodsReceiptValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GoodsReceiptServiceImpl implements GoodsReceiptService {

    private static final String GRN_NOT_FOUND = "Goods receipt not found with id: ";
    private static final String PO_NOT_FOUND = "Purchase order not found with id: ";
    private static final String WAREHOUSE_NOT_FOUND = "Warehouse not found with id: ";

    private static final String REF_TYPE_GOODS_RECEIPT = "GOODS_RECEIPT";

    private final GoodsReceiptRepository goodsReceiptRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductBatchRepository productBatchRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionService inventoryTransactionService;
    private final UserRepository userRepository;
    private final GoodsReceiptMapper mapper;
    private final GoodsReceiptValidator validator;
    private final ApplicationEventPublisher eventPublisher;


    // ═══════════════════════════════════════════════════════════════════════
    // Reads
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public List<GoodsReceiptResponseDTO> getAllGoodsReceipts() {
        return mapper.toResponseDtoList(goodsReceiptRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GoodsReceiptResponseDTO> getGoodsReceiptsByPurchaseOrder(Long purchaseOrderId) {
        return mapper.toResponseDtoList(
                goodsReceiptRepository.findByPurchaseOrderIdOrderByCreatedAtDesc(purchaseOrderId));
    }

    @Override
    @Transactional(readOnly = true)
    public GoodsReceiptDTO getGoodsReceiptById(Long id) {

        GoodsReceipt grn = findGoodsReceiptOrThrow(id);
        return mapper.toDto(grn);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Create / Update / Delete (DRAFT lifecycle — no stock impact)
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    @Transactional
    public GoodsReceiptDTO createGoodsReceipt(GoodsReceiptCreateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Goods recepit data is request");
        }

        PurchaseOrder po = findPurchaseOrderOrThrow(dto.getPurchaseOrderId());
        Warehouse warehouse = findWarehouseOrThrow(dto.getWarehouseId());

        // Header validation
        validator.validatePurchaseOrderReceivable(po);
        // validator.validateSupplierMatches(po, po.getSupplier().getId());
        // Item validation (belongs to PO, quantities, batch rules)
        validator.validateItems(po, dto.getItems());

        GoodsReceipt grn = GoodsReceipt.builder()
                .grnNumber(generateGrnNumber())
                .purchaseOrder(po)
                .supplier(po.getSupplier()) // derived — never trusted from client
                .branch(po.getBranch()) // derived — never trusted from client
                .warehouse(warehouse)
                .status(GoodsReceiptStatus.DRAFT)
                .receivedDate(dto.getReceivedDate() != null ? dto.getReceivedDate() : LocalDate.now())
                .receivedBy(currentUserOrNull())
                .note(dto.getNote())
                .build();

        dto.getItems().forEach(itemDto -> grn.addItem(buildItem(po, itemDto)));

        return mapper.toDto(goodsReceiptRepository.save(grn));
    }

    @Override
    @Transactional
    public GoodsReceiptDTO updateGoodsReceipt(Long id, GoodsReceiptUpdateDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Goods receipt update data is required");
        }
        GoodsReceipt grn = findGoodsReceiptOrThrow(id);
        validator.validateEditable(grn);

        PurchaseOrder po = grn.getPurchaseOrder();
        validator.validatePurchaseOrderReceivable(po);
        validator.validateItems(po, dto.getItems());

        Warehouse warehouse = findWarehouseOrThrow(dto.getWarehouseId());

        grn.setWarehouse(warehouse);
        if (dto.getReceivedDate() != null) {
            grn.setReceivedDate(dto.getReceivedDate());
        }
        grn.setNote(dto.getNote());

        // Replace items wholesale (orphanRemoval deletes the old rows)
        grn.clearItems();
        dto.getItems().forEach(itemDto -> grn.addItem(buildItem(po, itemDto)));

        return mapper.toDto(goodsReceiptRepository.save(grn));
    }

    @Override
    @Transactional
    public void deleteGoodsReceipt(Long id) {
        GoodsReceipt grn = findGoodsReceiptOrThrow(id);
        validator.validateEditable(grn); // only DRAFT can be hard-deleted
        goodsReceiptRepository.delete(grn);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Status transitions
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    @Transactional
    public GoodsReceiptDTO startReceiving(Long id) {
        GoodsReceipt grn = findGoodsReceiptOrThrow(id);
        validator.validateCanStartReceiving(grn);
        grn.setStatus(GoodsReceiptStatus.RECEIVED);
        return mapper.toDto(goodsReceiptRepository.save(grn));
    }

    /**
     * The heart of the module. Everything below happens in ONE transaction —
     * if any step fails (batch creation, inventory update), the whole receipt
     * rolls back and the PO is untouched.
     */
    @Transactional
    public GoodsReceiptDTO completeGoodsReceipt(Long id) {

        GoodsReceipt grn = findGoodsReceiptOrThrow(id);

        validator.validateCanComplete(grn);

        PurchaseOrder po = grn.getPurchaseOrder();

        validator.validatePurchaseOrderReceivable(po);

        // 1. Validate remaining quantities before changing anything
        validator.validateRemainingAtCompletion(grn);

        // 2. Update PO using accepted quantities only
        for (GoodsReceiptItem item : grn.getItems()) {
            applyToPurchaseOrderItem(item);
        }

        // 3. Update PO status
        updatePurchaseOrderStatus(po);

        // 4. Post accepted stock to inventory
        for (GoodsReceiptItem item : grn.getItems()) {
            if (nz(item.getAcceptedQuantity()) > 0) {
                postToInventory(grn, item);
            }
        }

        // 5. Mark GRN completed
        grn.setStatus(GoodsReceiptStatus.COMPLETED);
        GoodsReceipt saved = goodsReceiptRepository.save(grn);

        // Publish event after successful completion.
        // Listener will execute after the transaction commits.
        eventPublisher.publishEvent(
                new GoodsReceiptCompletedEvent(
                        saved.getId(),
                        saved.getPurchaseOrder().getId(),
                        saved.getBranch().getId()
                )
        );

        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public GoodsReceiptDTO cancelGoodsReceipt(Long id) {
        GoodsReceipt grn = findGoodsReceiptOrThrow(id);
        validator.validateCanCancel(grn);
        grn.setStatus(GoodsReceiptStatus.CANCELLED);
        return mapper.toDto(goodsReceiptRepository.save(grn));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Dashboard
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public GoodsReceiptDashboardDTO getDashboard() {
        LocalDate today = LocalDate.now();
        return GoodsReceiptDashboardDTO.builder()
                .todayReceipts(goodsReceiptRepository.countTodayReceipts(today))
                .pendingReceipts(goodsReceiptRepository.countByStatusIn(
                        List.of(GoodsReceiptStatus.DRAFT, GoodsReceiptStatus.RECEIVED)))
                .completedReceipts(goodsReceiptRepository.countByStatusIn(
                        List.of(GoodsReceiptStatus.COMPLETED)))
                .damagedItems(goodsReceiptRepository.sumDamagedItems())
                .recentReceipts(goodsReceiptRepository.findRecentReceipts(PageRequest.of(0, 10)))
                .pendingPurchaseOrders(goodsReceiptRepository.findPendingPurchaseOrders(PageRequest.of(0, 10)))
                .topSuppliers(goodsReceiptRepository.findTopSuppliers(PageRequest.of(0, 5)))
                .monthlyTrend(goodsReceiptRepository.findMonthlyTrend(today.minusMonths(11).withDayOfMonth(1)))
                .build();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Private — building
    // ═══════════════════════════════════════════════════════════════════════

    private GoodsReceiptItem buildItem(PurchaseOrder po, GoodsReceiptItemCreateDTO dto) {
        PurchaseOrderItem poItem = po.getItems().stream()
                .filter(i -> i.getId().equals(dto.getPurchaseOrderItemId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order item not found with id: " + dto.getPurchaseOrderItemId()));

        return GoodsReceiptItem.builder()
                .purchaseOrderItem(poItem)
                .product(poItem.getProduct())
                .productVariant(poItem.getVariant())
                .requestedQuantity(poItem.getRequestedQuantity()) // snapshot
                .receivedQuantity(dto.getReceivedQuantity())
                .acceptedQuantity(dto.getAcceptedQuantity())
                .damagedQuantity(nz(dto.getDamagedQuantity()))
                .rejectedQuantity(nz(dto.getRejectedQuantity()))
                .unitCost(poItem.getUnitCost()) // snapshot
                .batchNumber(dto.getBatchNumber())
                .expiryDate(dto.getExpiryDate())
                .manufactureDate(dto.getManufactureDate())
                .note(dto.getNote())
                .build();
    }

    /**
     * GRN-yyyyMMdd-0001 — sequence resets daily, unique constraint is the backstop.
     */
    private String generateGrnNumber() {
        String prefix = "GRN-" + LocalDate.now().toString().replace("-", "") + "-";
        long next = goodsReceiptRepository.countByGrnNumberStartingWith(prefix) + 1;
        String candidate = prefix + String.format("%04d", next);
        while (goodsReceiptRepository.existsByGrnNumber(candidate)) {
            candidate = prefix + String.format("%04d", ++next);
        }
        return candidate;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Private — PO integration
    // ═══════════════════════════════════════════════════════════════════════

    private void applyToPurchaseOrderItem(GoodsReceiptItem grnItem) {

        PurchaseOrderItem poItem = grnItem.getPurchaseOrderItem();

        int accepted = nz(grnItem.getAcceptedQuantity());

        int newReceived =
                nz(poItem.getReceivedQuantity()) + accepted;

        if (newReceived > poItem.getRequestedQuantity()) {
            throw new UserException(
                    "Accepted quantity exceeds remaining purchase order quantity"
            );
        }

        poItem.setReceivedQuantity(newReceived);

        poItem.setRemainingQuantity(
                poItem.getRequestedQuantity() - newReceived
        );

        purchaseOrderItemRepository.save(poItem);
    }

    private void updatePurchaseOrderStatus(PurchaseOrder po) {
        boolean allReceived = po.getItems().stream()
                .allMatch(i -> nz(i.getRemainingQuantity()) == 0);

        if (allReceived) {
            po.setStatus(PurchaseOrderStatus.RECEIVED);
            po.setReceivedDate(LocalDate.now());
        } else {
            po.setStatus(PurchaseOrderStatus.PARTIALLY_RECEIVED);
        }
        purchaseOrderRepository.save(po);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Private — Inventory integration
    // Flow per accepted line: batch (if tracked) → ledger entry → stock +
    // ═══════════════════════════════════════════════════════════════════════

    private void postToInventory(GoodsReceipt grn, GoodsReceiptItem item) {

        int accepted = nz(item.getAcceptedQuantity());

        if (accepted <= 0) {
            return;
        }

        if (grn.getBranch() == null) {
            throw new InventoryValidationException(
                    "Goods receipt branch is required"
            );
        }

        if (grn.getWarehouse() == null
                || grn.getWarehouse().getBranch() == null) {
            throw new InventoryValidationException(
                    "Goods receipt warehouse and its branch are required"
            );
        }

        if (!grn.getWarehouse().getBranch().getId()
                .equals(grn.getBranch().getId())) {
            throw new InventoryValidationException(
                    "Warehouse does not belong to goods receipt branch"
            );
        }

        // 1. Create/update batch when applicable.
        if (isBatchTracked(item)) {
            upsertProductBatch(grn, item, accepted);
        }

        // 2. Find or create inventory.
        Inventory inventory = inventoryRepository
                .findByProductIdAndProductVariantIdAndWarehouseId(
                        item.getProduct().getId(),
                        item.getProductVariant() != null
                                ? item.getProductVariant().getId()
                                : null,
                        grn.getWarehouse().getId()
                )
                .orElseGet(() -> Inventory.builder()
                        .branch(grn.getBranch())
                        .product(item.getProduct())
                        .productVariant(item.getProductVariant())
                        .warehouse(grn.getWarehouse())
                        .quantity(0)
                        .build()
                );

        // 3. Validate inventory belongs to this branch.
        if (inventory.getBranch() == null
                || !inventory.getBranch().getId()
                .equals(grn.getBranch().getId())) {
            throw new InventoryValidationException(
                    "Inventory branch does not match goods receipt branch"
            );
        }

        // 4. Persist first, especially when this is a new inventory row.
        inventory = inventoryRepository.save(inventory);

        // 5. Record immutable stock movement.
        inventoryTransactionService.recordTransaction(
                inventory,
                accepted,
                MovementType.PURCHASE, // Replace with your actual enum constant
                item.getUnitCost(),
                InventoryTransaction.REF_GOODS_RECEIPT,
                grn.getId(),
                item.getId(),
                grn.getReceivedBy(),
                "Goods receipt " + grn.getGrnNumber()
        );

        // 6. Update current stock.
        int currentQuantity = nz(inventory.getQuantity());

        inventory.setQuantity(currentQuantity + accepted);

        inventoryRepository.save(inventory);
    }

    private boolean isBatchTracked(GoodsReceiptItem item) {
        return item.getBatchNumber() != null && !item.getBatchNumber().isBlank()
                && item.getExpiryDate() != null;
    }

    /**
     * Same lot arriving in a second delivery INCREMENTS the existing batch —
     * a blind insert would violate the (warehouse, product, batch_no)
     * unique constraint.
     */
    private void upsertProductBatch(GoodsReceipt grn, GoodsReceiptItem item, int accepted) {
        productBatchRepository
                .findByWarehouseIdAndProductIdAndBatchNo(
                        grn.getWarehouse().getId(),
                        item.getProduct().getId(),
                        item.getBatchNumber())
                .ifPresentOrElse(
                        batch -> {
                            batch.setQuantity(nz(batch.getQuantity()) + accepted);
                            batch.setRemainingQuantity(nz(batch.getRemainingQuantity()) + accepted);
                            productBatchRepository.save(batch);
                        },
                        () -> productBatchRepository.save(ProductBatch.builder()
                                .branch(grn.getBranch()) // NOT NULL on product_batches too
                                .warehouse(grn.getWarehouse())
                                .product(item.getProduct())
                                .variant(item.getProductVariant())
                                .supplier(grn.getSupplier()) // traceability — who delivered this lot
                                .batchNo(item.getBatchNumber())
                                .expiryDate(item.getExpiryDate())
                                .manufactureDate(item.getManufactureDate())
                                .quantity(accepted)
                                .remainingQuantity(accepted)
                                .purchasePrice(item.getUnitCost())
                                .build()));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Private — lookups
    // ═══════════════════════════════════════════════════════════════════════

    private GoodsReceipt findGoodsReceiptOrThrow(Long id) {
        return goodsReceiptRepository.findWithItemsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GRN_NOT_FOUND + id));
    }

    private PurchaseOrder findPurchaseOrderOrThrow(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PO_NOT_FOUND + id));
    }

    private Warehouse findWarehouseOrThrow(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(WAREHOUSE_NOT_FOUND + id));
    }

    /**
     * Resolves the authenticated user; null when unauthenticated (e.g. system
     * jobs).
     */
    private User currentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        if (!authentication.isAuthenticated()) {
            return null;
        }
        String username = authentication.getName();
        if (username == null || username.isBlank() || "anonymousUser".equals(username)) {
            return null;
        }
        return userRepository.findByEmail(username).orElse(null);
    }

    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }
}