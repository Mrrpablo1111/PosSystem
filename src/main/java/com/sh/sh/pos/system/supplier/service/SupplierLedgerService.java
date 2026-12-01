package com.sh.sh.pos.system.supplier.service;


import com.sh.sh.pos.system.supplier.dto.SupplierLedgerDTO;

public interface SupplierLedgerService {

    SupplierLedgerDTO getLedger(Long supplierId);

}