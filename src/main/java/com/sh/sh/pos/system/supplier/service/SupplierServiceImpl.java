
package com.sh.sh.pos.system.supplier.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sh.sh.pos.system.domain.SupplierStatus;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.store.repository.StoreRepository;
import com.sh.sh.pos.system.supplier.dto.SupplierDTO;
import com.sh.sh.pos.system.supplier.dto.request.SupplierCreateRequest;
import com.sh.sh.pos.system.supplier.dto.request.SupplierUpdateRequest;
import com.sh.sh.pos.system.supplier.mapper.SupplierMapper;
import com.sh.sh.pos.system.supplier.model.Supplier;
import com.sh.sh.pos.system.supplier.repository.SupplierRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierServiceImpl implements SupplierService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final StoreRepository storeRepository;
    private final SecurityUtil securityUtil;

    /*
     * CREATE SUPPLIER
     */
    @Override
    @Transactional
    public SupplierDTO create(SupplierCreateRequest request) {

        validateCreateRequest(request);

        Store store = getAuthorizedCurrentStore();
        String code = normalizeCode(request.getCode());

        validateUniqueCode(code, store.getId());

        Supplier supplier = supplierMapper.toEntity(request);

        // Always assign tenant ownership from authenticated user.
        supplier.setCode(code);
        supplier.setStore(store);

        // Initialize protected fields.
        supplier.setStatus(SupplierStatus.ACTIVE);
        supplier.setOpeningBalance(ZERO);
        supplier.setCurrentBalance(ZERO);

        Supplier savedSupplier = supplierRepository.save(supplier);

        return supplierMapper.toDTO(savedSupplier);
    }

    /*
     * UPDATE SUPPLIER
     */
    @Override
    @Transactional
    public SupplierDTO update(
            Long id,
            SupplierUpdateRequest request
    ) {

        if (request == null) {
            throw new UserException(
                    "Supplier update request is required"
            );
        }

        Store store = getAuthorizedCurrentStore();

        Supplier supplier = findSupplierForStore(
                id,
                store.getId()
        );

        supplierMapper.updateEntity(request, supplier);

        /*
         * Do not allow ordinary profile updates to change:
         * - Supplier code
         * - Store ownership
         * - Supplier status
         * - Opening balance
         * - Current balance
         *
         * These fields are protected by SupplierMapper.
         */

        return supplierMapper.toDTO(supplier);
    }

    /*
     * GET SUPPLIER BY ID
     */
    @Override
    public SupplierDTO getById(Long id) {

        Store store = getAuthorizedCurrentStore();

        Supplier supplier = findSupplierForStore(
                id,
                store.getId()
        );

        return supplierMapper.toDTO(supplier);
    }

    /*
     * GET ALL SUPPLIERS FOR CURRENT STORE
     */
    @Override
    public List<SupplierDTO> getAll() {

        Store store = getAuthorizedCurrentStore();

        return supplierRepository
                .findAllByStore_IdOrderByNameAsc(store.getId())
                .stream()
                .map(supplierMapper::toDTO)
                .toList();
    }

    /*
     * DEACTIVATE SUPPLIER
     */
    @Override
    @Transactional
    public void inactive(Long id) {

        changeStatus(id, SupplierStatus.INACTIVE);
    }

    /*
     * ACTIVATE SUPPLIER
     */
    @Override
    @Transactional
    public void activate(Long id) {

        changeStatus(id, SupplierStatus.ACTIVE);
    }

    /*
     * CHANGE SUPPLIER STATUS
     */
    private void changeStatus(
            Long supplierId,
            SupplierStatus status
    ) {

        Store store = getAuthorizedCurrentStore();

        Supplier supplier = findSupplierForStore(
                supplierId,
                store.getId()
        );

        if (supplier.getStatus() == status) {
            return;
        }

        supplier.setStatus(status);

        // JPA dirty checking updates the managed entity at commit.
    }

    /*
     * FIND SUPPLIER BY ID WITH TENANT OWNERSHIP CHECK
     */
    private Supplier findSupplierForStore(
            Long supplierId,
            Long storeId
    ) {

        return supplierRepository
                .findByIdAndStore_Id(supplierId, storeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Supplier not found: " + supplierId
                        )
                );
    }

    /*
     * VALIDATE SUPPLIER CODE UNIQUENESS
     */
    private void validateUniqueCode(
            String code,
            Long storeId
    ) {

        if (supplierRepository.existsByCodeAndStore_Id(
                code,
                storeId
        )) {
            throw new UserException(
                    "Supplier code already exists in this store"
            );
        }
    }

    /*
     * NORMALIZE SUPPLIER CODE
     */
    private String normalizeCode(String code) {

        if (!StringUtils.hasText(code)) {
            throw new UserException(
                    "Supplier code is required"
            );
        }

        return code.trim();
    }

    /*
     * VALIDATE CREATE REQUEST
     */
    private void validateCreateRequest(
            SupplierCreateRequest request
    ) {

        if (request == null) {
            throw new UserException(
                    "Supplier request is required"
            );
        }

        normalizeCode(request.getCode());
    }

    /*
     * GET CURRENT STORE AND CHECK AUTHORIZATION
     */
    private Store getAuthorizedCurrentStore() {

        Long storeId = securityUtil.getCurrentStoreId();

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Store not found"
                        )
                );

        securityUtil.checkAuthority(store);

        return store;
    }
}
