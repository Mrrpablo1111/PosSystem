package com.sh.sh.pos.system.notification.email;


import com.sh.sh.pos.system.inventory.service.event.GoodsReceiptCompletedEvent;
import com.sh.sh.pos.system.notification.email.service.SupplierEmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoodsReceiptEmailListener {

    private final SupplierEmailService supplierEmailService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleGoodsReceiptCompleted(
            GoodsReceiptCompletedEvent event) {

        if (event == null || event.goodsReceiptId() == null) {
            log.warn("Invalid GoodsReceiptCompletedEvent received");
            return;
        }

        try {

            log.info(
                    "Processing supplier email for completed GRN: {}",
                    event.goodsReceiptId()
            );

            supplierEmailService.sendGoodsReceiptConfirmation(
                    event.goodsReceiptId()
            );

        } catch (Exception exception) {

            // The GRN transaction has already committed.
            // Do not make the completed GRN appear to have failed.
            log.error(
                    "Could not queue supplier email for GRN {}: {}",
                    event.goodsReceiptId(),
                    exception.getMessage(),
                    exception
            );
        }
    }
}