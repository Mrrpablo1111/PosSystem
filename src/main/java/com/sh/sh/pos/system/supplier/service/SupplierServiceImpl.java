package com.sh.sh.pos.system.supplier.service;

import java.math.BigDecimal;
import java.util.List;

import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.supplier.dto.request.SupplierCreateRequest;
import com.sh.sh.pos.system.supplier.dto.request.SupplierUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.SupplierStatus;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.supplier.mapper.SupplierMapper;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.supplier.model.Supplier;
import com.sh.sh.pos.system.supplier.dto.SupplierDTO;
import com.sh.sh.pos.system.store.repository.StoreRepository;
import com.sh.sh.pos.system.supplier.repository.SupplierRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final StoreRepository storeRepository;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    public SupplierDTO create(SupplierCreateRequest request) {

        Long storeId = securityUtil.getCurrentStoreId();

        if (supplierRepository.existsByCode(request.getCode())) {
            throw new UserException("Supplier code already exists");
        }

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Store not found"));

        Supplier supplier = supplierMapper.toEntity(request);

        supplier.setStore(store);
        supplier.setStatus(SupplierStatus.ACTIVE);
        supplier.setOpeningBalance(BigDecimal.ZERO);
        supplier.setCurrentBalance(BigDecimal.ZERO);

        Supplier saved = supplierRepository.save(supplier);

        return supplierMapper.toDTO(saved);
    }
    @Override
    @Transactional
    public SupplierDTO update(Long id, SupplierUpdateRequest request) {

        Long storeId = securityUtil.getCurrentStoreId();

        Supplier supplier = supplierRepository
                .findByIdAndStoreId(id, storeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Supplier not found"));

        supplierMapper.updateEntity(request, supplier);

        Supplier updated = supplierRepository.save(supplier);

        return supplierMapper.toDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierDTO getById(Long id) {

        Long storeId = securityUtil.getCurrentStoreId();

        Supplier supplier = supplierRepository
                .findByIdAndStoreId(id, storeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Supplier not found"));

        return supplierMapper.toDTO(supplier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierDTO> getByStore(Long storeId) {

        return supplierRepository.findByStoreId(storeId)
                .stream()
                .map(supplierMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public void inactive(Long id) {
        setStatus(id, SupplierStatus.INACTIVE);
    }

    @Override
    @Transactional
    public void activate(Long id) {
        setStatus(id, SupplierStatus.ACTIVE);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private Supplier findSupplierOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier not found with id: " + id));
    }

    private void setStatus(Long id, SupplierStatus status) {
        Supplier supplier = findSupplierOrThrow(id);
        supplier.setStatus(status);
        supplierRepository.save(supplier);
    }
}