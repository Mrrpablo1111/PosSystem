
package com.sh.sh.pos.system.purchase.repository;

import java.util.List;
import java.util.Optional;

import com.sh.sh.pos.system.domain.PurchaseInvoiceStatus;
import com.sh.sh.pos.system.purchase.model.PurchaseInvoice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface PurchaseInvoiceRepository
        extends JpaRepository<PurchaseInvoice, Long> {

    /**
     * Find invoice belonging to the current store.
     */
    Optional<PurchaseInvoice> findByIdAndStoreId(
            Long id,
            Long storeId
    );

    /**
     * Load invoice with its items for detail operations.
     */
    @Query("""
        SELECT DISTINCT pi
        FROM PurchaseInvoice pi
        LEFT JOIN FETCH pi.items items
        LEFT JOIN FETCH items.purchaseOrderItem
        LEFT JOIN FETCH items.goodsReceiptItem
        WHERE pi.id = :id
          AND pi.store.id = :storeId
        """)
    Optional<PurchaseInvoice> findByIdWithItemsAndStoreId(
            @Param("id") Long id,
            @Param("storeId") Long storeId
    );


    // Lock invoice before recording a payment.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT pi
    FROM PurchaseInvoice pi
    WHERE pi.id = :invoiceId
      AND pi.store.id = :storeId
    """)
    Optional<PurchaseInvoice> findByIdAndStoreIdForPayment(
            @Param("invoiceId") Long invoiceId,
            @Param("storeId") Long storeId
    );



    /**
     * Get all invoices for the current store.
     */
    List<PurchaseInvoice> findAllByStoreIdOrderByCreatedAtDesc(
            Long storeId
    );


    /**
     * Check duplicate invoice number within the current store.
     */
    boolean existsByStoreIdAndInvoiceNumber(
            Long storeId,
            String invoiceNumber
    );

    /**
     * Find invoices associated with a PO and store.
     */
    List<PurchaseInvoice> findAllByPurchaseOrderIdAndStoreId(
            Long purchaseOrderId,
            Long storeId
    );

    List<PurchaseInvoice> findAllBySupplier_IdAndStore_IdAndStatus(
            Long supplierId,
            Long storeId,
            PurchaseInvoiceStatus status
    );

    List<PurchaseInvoice> findAllByPurchaseOrder_IdAndStore_Id(
            Long purchaseOrderId,
            Long storeId
    );


}
