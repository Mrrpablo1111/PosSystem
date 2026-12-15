package com.sh.sh.pos.system.warehouse.service;

import java.util.List;
import java.util.Locale;

import com.sh.sh.pos.system.warehouse.dto.request.WarehouseCreateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.warehouse.mapper.WarehousesMapper;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.warehouse.dto.response.WarehouseDTO;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.warehouse.repository.WarehouseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final BranchRepository branchRepository;
    private final WarehousesMapper warehousesMapper;

    @Override
    @Transactional
    public WarehouseDTO create(WarehouseCreateRequest request) {
        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with id: " + request.getBranchId()));

        // Normalize the code.
        String code = normalizeCode(request.getCode());

        //Check uniqueness within this branch only.
        if (warehouseRepository.existsByBranchIdAndCode(branch.getId(), code)) {
            throw new UserException(
                    "Warehouse code already exists in this branch: " + code);
        }

        //If this is the new default, unset the old default.
        boolean isDefault = Boolean.TRUE.equals(request.getIsDefault());

        if (isDefault) {
            unsetCurrentDefault(branch.getId(), null);
        }

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            unsetCurrentDefault(branch.getId(), null);
        }

        // Create warehouse
        Warehouse warehouse = Warehouse.builder()
                .code(code)
                .name(request.getName().trim())
                .address(request.getAddress())
                .description(request.getDescription())
                .isDefault(isDefault)
                .branch(branch)
                .active(true)
                .build();

        Warehouse savedWarehouse = warehouseRepository.save(warehouse);

        return warehousesMapper.toDTO(savedWarehouse);
    }


    @Override
    @Transactional
    public WarehouseDTO update(Long id, WarehouseDTO dto) {

        Warehouse warehouse = findWarehouseOrThrow(id);

        if (Boolean.TRUE.equals(dto.getIsDefault())) {
            unsetCurrentDefault(warehouse.getBranch().getId(), warehouse.getId());
        }

        // Check that the current user is authorized to manage
        // the branch that owns this warehouse.
        boolean isDefault = Boolean.TRUE.equals(dto.getIsDefault());
        if (isDefault) {
            unsetCurrentDefault(
                    warehouse.getBranch().getId(),
                    warehouse.getId());
        }

        warehouse.setName(dto.getName());
        warehouse.setAddress(dto.getAddress());
        warehouse.setDescription(dto.getDescription());
        warehouse.setIsDefault(isDefault);

        // Warehouse code and branch are intentionally immutable here.
        Warehouse updatedWarehouse = warehouseRepository.save(warehouse);
        return warehousesMapper.toDTO(updatedWarehouse);
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseDTO getById(Long id){
        Warehouse warehouse = findWarehouseOrThrow(id);
        return warehousesMapper.toDTO(warehouse);
    };

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseDTO> getAll() {

        // WARNING:
        // This is not tenant-safe. Do not expose this global query
        // in a multi-tenant application.
        return warehousesMapper.toDTOList(
                warehouseRepository.findByActiveTrue());
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseDTO> getByBranch(Long branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with id: " + branchId));


        // IMPORTANT: Authorize this branch before returning its warehouses.
        return warehousesMapper.toDTOList(
                warehouseRepository.findByBranchIdAndActiveTrue(branch.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseDTO getDefaultWarehouse(Long branchId) {

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with id: " + branchId));

        // IMPORTANT: Authorize this branch before returning its default warehouse.

        Warehouse warehouse = warehouseRepository
                .findByBranchIdAndIsDefaultTrueAndActiveTrue(branch.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active default warehouse not found for branch id: " + branchId));

        return warehousesMapper.toDTO(warehouse);
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        // IMPORTANT: Authorize the warehouse's branch before changing it.
        Warehouse warehouse = findWarehouseOrThrow(id);
        warehouse.setActive(false);
        warehouseRepository.save(warehouse);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private Warehouse findWarehouseOrThrow(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Warehouse not found with id: " + id));
    }

    private String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new UserException("Warehouse code is required");
        }

        return code.trim().toUpperCase(Locale.ROOT);
    }


    /**
     * Unsets the current default warehouse for the branch, if one exists and it
     * isn't the warehouse currently being modified ({@code excludeId}).
     */
    private void unsetCurrentDefault(Long branchId, Long excludeId) {

        warehouseRepository.findByBranchIdAndIsDefaultTrue(branchId)
                .filter(existing ->
                        excludeId == null || !existing.getId().equals(excludeId))
                .ifPresent(existing -> {
                    existing.setIsDefault(false);
                    warehouseRepository.save(existing);
                });
    }
}