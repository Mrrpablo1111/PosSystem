package com.sh.sh.pos.system.purchase.service;

import java.util.List;


import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceCreateRequest;
import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceDTO;

public interface PurchaseInvoiceService {

    PurchaseInvoiceDTO create(PurchaseInvoiceCreateRequest request);

    PurchaseInvoiceDTO getById(Long id);

    List<PurchaseInvoiceDTO> getAll();

    PurchaseInvoiceDTO approve(Long id);

    PurchaseInvoiceDTO post(Long id);

    PurchaseInvoiceDTO cancel(Long id);

    List<PurchaseInvoiceDTO> getByPurchaseOrderId(Long purchaseOrderId);
}