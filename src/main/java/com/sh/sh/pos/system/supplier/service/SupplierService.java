package com.sh.sh.pos.system.supplier.service;

import java.util.List;

import com.sh.sh.pos.system.supplier.dto.SupplierDTO;

public interface SupplierService {

    SupplierDTO create(SupplierDTO dto);

    SupplierDTO update(Long id, SupplierDTO dto);

    SupplierDTO getById(Long id);

    List<SupplierDTO> getByStore(Long storeId);

    
    void inactive(Long id);

    void activate(Long id);
}