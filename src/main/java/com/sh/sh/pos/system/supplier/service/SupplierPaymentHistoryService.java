package com.sh.sh.pos.system.supplier.service;


import com.sh.sh.pos.system.supplier.dto.SupplierPaymentHistoryDTO;

import java.util.List;


public interface SupplierPaymentHistoryService {

    List<SupplierPaymentHistoryDTO> getBySupplier(Long supplierId);

    List<SupplierPaymentHistoryDTO> getByInvoice(Long invoiceId);
}