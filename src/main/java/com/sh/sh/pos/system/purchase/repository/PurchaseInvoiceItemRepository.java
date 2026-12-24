package com.sh.sh.pos.system.purchase.repository;

import com.sh.sh.pos.system.domain.PurchaseInvoiceStatus;
import com.sh.sh.pos.system.purchase.model.PurchaseOrderItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.purchase.model.PurchaseInvoiceItem;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PurchaseInvoiceItemRepository
        extends JpaRepository<PurchaseInvoiceItem, Long> {

    /**
     * Total quantity already reserved or invoiced against a goods receipt item.
     *
     * DRAFT, APPROVED and POSTED invoices count.
     * CANCELLED invoices are excluded.
     */
    @Query("""
        SELECT COALESCE(SUM(i.quantity), 0)
        FROM PurchaseInvoiceItem i
        WHERE i.goodsReceiptItem.id = :goodsReceiptItemId
          AND i.purchaseInvoice.status <> :cancelledStatus
        """)
    Long sumInvoicedQuantityByGoodsReceiptItem(
            @Param("goodsReceiptItemId") Long goodsReceiptItemId,
            @Param("cancelledStatus") PurchaseInvoiceStatus cancelledStatus
    );
}