package com.sh.sh.pos.system.supplier.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.supplier.model.SupplierPayment;

public interface SupplierPaymentRepository
        extends JpaRepository<SupplierPayment, Long> {
    List<SupplierPayment> findBySupplierId(Long supplierId);

    List<SupplierPayment> findByPurchaseInvoiceId(Long invoiceId);
}