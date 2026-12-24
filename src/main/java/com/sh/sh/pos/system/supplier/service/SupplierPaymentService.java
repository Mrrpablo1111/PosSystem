package com.sh.sh.pos.system.supplier.service;

import com.sh.sh.pos.system.supplier.dto.SupplierPaymentDTO;
import com.sh.sh.pos.system.supplier.dto.request.CreateSupplierPaymentRequest;

public interface SupplierPaymentService {

    SupplierPaymentDTO create(CreateSupplierPaymentRequest request);

}