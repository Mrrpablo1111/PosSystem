package com.sh.sh.pos.system.supplier.service;


import com.sh.sh.pos.system.supplier.dto.SupplierLedgerDTO;
import com.sh.sh.pos.system.supplier.dto.SupplierLedgerInvoiceDTO;

public interface SupplierLedgerService {

    SupplierLedgerDTO getLedger(Long supplierId);
    SupplierLedgerInvoiceDTO getSupplierInvoice(
            Long supplierId,
            Long invoiceId
    );

}