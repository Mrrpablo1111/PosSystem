package com.sh.sh.pos.system.notification.email.service;

import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.repository.GoodsReceiptRepository;
import com.sh.sh.pos.system.notification.email.EmailQueuePublisher;
import com.sh.sh.pos.system.notification.email.dto.EmailDTO;
import com.sh.sh.pos.system.notification.email.template.GoodsReceiptEmailTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierEmailServiceImpl implements SupplierEmailService {
    private final GoodsReceiptRepository goodsReceiptRepository;
    private final EmailQueuePublisher emailQueuePublisher;
    private final GoodsReceiptEmailTemplate emailTemplate;

    @Override
    @Transactional(readOnly = true)
    public void sendGoodsReceiptConfirmation(Long goodsReceiptId) {

        GoodsReceipt grn = goodsReceiptRepository
                .findWithItemsById(goodsReceiptId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Goods Receipt not found: " + goodsReceiptId
                ));

        if (grn.getStatus() !=
                com.sh.sh.pos.system.enums.GoodsReceiptStatus.COMPLETED) {

            log.warn(
                    "Supplier email skipped because GRN is not completed: id={}, status={}",
                    goodsReceiptId,
                    grn.getStatus()
            );
            return;
        }

        String supplierEmail = grn.getSupplier().getEmail();

        if (supplierEmail == null || supplierEmail.isBlank()) {

            log.warn(
                    "Supplier email skipped: supplier has no email. grnId={}, supplierId={}",
                    grn.getId(),
                    grn.getSupplier().getId()
            );
            return;
        }

        if (grn.getBranch() == null
                || grn.getBranch().getStore() == null
                || grn.getBranch().getStore().getId() == null) {

            log.error(
                    "Supplier email skipped: store could not be resolved for GRN {}",
                    grn.getId()
            );
            return;
        }

        Long storeId = grn.getBranch().getStore().getId();

        String subject = "Goods Receipt Confirmation - "
                + grn.getGrnNumber();

        String htmlBody = emailTemplate
                .buildGoodsReceiptCompletedEmail(grn);

        EmailDTO email = EmailDTO.builder()
                .to(supplierEmail.trim())
                .subject(subject)
                .body(htmlBody)
                .storeId(storeId)
                // Keep null: EmailWorker generates a PO PDF
                // whenever purchaseOrderId is populated.
                .purchaseOrderId(null)
                .goodsReceiptId(grn.getId())
                .build();

        emailQueuePublisher.enqueue(email);

        log.info(
                "Goods Receipt supplier email queued: grnId={}, grnNumber={}, supplierEmail={}, storeId={}",
                grn.getId(),
                grn.getGrnNumber(),
                supplierEmail,
                storeId
        );
    }
}
