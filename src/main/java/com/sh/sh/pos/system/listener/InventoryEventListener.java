package com.sh.sh.pos.system.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;


// ADAPT: your real notification service interface
import com.sh.sh.pos.system.inventory.service.InventoryNotificationService;
import com.sh.sh.pos.system.inventory.service.event.GoodsReceiptCompletedEvent;
import com.sh.sh.pos.system.inventory.service.event.InventoryLowStockEvent;
import com.sh.sh.pos.system.inventory.service.event.InventoryUpdatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * All @TransactionalEventListener methods use phase = AFTER_COMMIT.
 * This is the detail that matters most: if a listener fired on the default
 * phase and the outer transaction later rolled back, a "goods received"
 * notification could go out for a receipt that was never actually saved.
 * AFTER_COMMIT guarantees the event only fires once the write is durable.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryEventListener {

    private final InventoryNotificationService notificationService;

    /**
     * Handles completed goods receipts.
     *
     * This event should be published only after the goods receipt
     * and its inventory changes have been successfully persisted.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onGoodsReceiptCompleted(GoodsReceiptCompletedEvent event) {

        log.info(
                "Goods receipt completed. receiptId={}, purchaseOrderId={}, branchId={}",
                event.goodsReceiptId(),
                event.purchaseOrderId(),
                event.branchId()
        );

        try {
            notificationService.notifyGoodsReceiptCompleted(
                    event.goodsReceiptId(),
                    event.branchId()
            );

        } catch (Exception exception) {
            log.error(
                    "Failed to send goods receipt notification. receiptId={}, branchId={}",
                    event.goodsReceiptId(),
                    event.branchId(),
                    exception
            );
        }
    }

    /**
     * Handles inventory quantity updates.
     *
     * This event is useful for logging, monitoring, and future
     * inventory dashboard cache invalidation.
     *
     * It does not send a user notification for every stock movement.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onInventoryUpdated(InventoryUpdatedEvent event) {

        log.debug(
                "Inventory updated. inventoryId={}, productId={}, warehouseId={}, " +
                        "onHand={}, reserved={}, available={}",
                event.inventoryId(),
                event.productId(),
                event.warehouseId(),
                event.onHandQuantity(),
                event.reservedQuantity(),
                event.availableQuantity()
        );

        // Future:
        // Invalidate inventory dashboard cache here if caching is introduced.
    }

    /**
     * Handles low-stock events.
     *
     * The InventoryService should publish this event only when
     * inventory crosses into the low-stock condition.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLowStock(InventoryLowStockEvent event) {

        log.warn(
                "Low stock detected. inventoryId={}, productId={}, warehouseId={}, " +
                        "available={}, reorderLevel={}",
                event.inventoryId(),
                event.productId(),
                event.warehouseId(),
                event.availableQuantity(),
                event.reorderLevel()
        );

        try {
            notificationService.notifyLowStock(
                    event.productId(),
                    event.warehouseId(),
                    event.availableQuantity()
            );

        } catch (Exception exception) {
            log.error(
                    "Failed to send low-stock notification. inventoryId={}, productId={}, warehouseId={}",
                    event.inventoryId(),
                    event.productId(),
                    event.warehouseId(),
                    exception
            );
        }
    }
}
