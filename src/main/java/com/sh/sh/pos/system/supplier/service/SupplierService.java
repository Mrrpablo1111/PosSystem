package com.sh.sh.pos.system.supplier.service;

import java.util.List;

import com.sh.sh.pos.system.supplier.dto.SupplierDTO;
import com.sh.sh.pos.system.supplier.dto.request.SupplierCreateRequest;
import com.sh.sh.pos.system.supplier.dto.request.SupplierUpdateRequest;

public interface SupplierService {

    SupplierDTO create(SupplierCreateRequest request);

    SupplierDTO update(Long id, SupplierUpdateRequest request);

    SupplierDTO getById(Long id);

    List<SupplierDTO> getByStore(Long storeId);

    
    void inactive(Long id);

    void activate(Long id);
}