package com.sh.sh.pos.system.supplier.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.supplier.model.SupplierPayment;

public interface SupplierPaymentRepository
        extends JpaRepository<SupplierPayment, Long> {

    @EntityGraph(attributePaths = {
            "supplier",
            "purchaseInvoice"
    })
    List<SupplierPayment> findAllBySupplier_IdAndPurchaseInvoice_Store_IdOrderByPaymentDateDescIdDesc(
            Long supplierId,
            Long storeId
    );

    @EntityGraph(attributePaths = {
            "supplier",
            "purchaseInvoice"
    })
    List<SupplierPayment> findAllByPurchaseInvoice_IdAndPurchaseInvoice_Store_IdOrderByPaymentDateDescIdDesc(
            Long invoiceId,
            Long storeId
    );
}