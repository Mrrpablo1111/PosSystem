package com.sh.sh.pos.system.branch.service;

import java.nio.file.AccessDeniedException;
import java.time.DayOfWeek;
import java.util.Comparator;
import java.util.List;

import com.sh.sh.pos.system.domain.BranchStatus;
import com.sh.sh.pos.system.domain.BranchType;
import com.sh.sh.pos.system.security.authorization.BranchAuthorization;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.branch.mapper.BranchMapper;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.branch.dto.BranchDTO;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.store.repository.StoreRepository;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final StoreRepository storeRepository;

    private final BranchMapper branchMapper;
    private final SecurityUtil securityUtil;
    private final BranchAuthorization branchAuthorization;

    // CREATE BRANCH
    @Override
    public BranchDTO createBranch(BranchDTO branchDTO) throws AccessDeniedException {

        User user = securityUtil.getCurrentUser();

        // Only super admin and store admin can create branches
        if (user.getRole() != UserRole.ROLE_ADMIN
                && user.getRole() != UserRole.ROLE_STORE_ADMIN) {

            throw new AccessDeniedException(
                    "Only super admin or store admin can create branches"
            );
        }

        Store store = resolveStoreForCreation(user, branchDTO.getStoreId());

        String branchName = normalizeBranchName(branchDTO.getName());

        validateBranchName(branchName, store.getId(), null);

        Branch branch = branchMapper.toEntity(branchDTO);

        // Relationships and system-controlled fields are assigned here
        branch.setStore(store);
        branch.setName(branchName);
        branch.setStatus(BranchStatus.ACTIVE);

        branch.setBranchType(
                branchDTO.getBranchType() != null
                        ? branchDTO.getBranchType()
                        : BranchType.STORE
        );
        Branch savedBranch = branchRepository.save(branch);

        return branchMapper.toDTO(savedBranch);
    }

    // UPDATE BRANCH
    @Override
    public BranchDTO updateBranch(Long id, BranchDTO branchDTO) throws AccessDeniedException {

        Branch branch = findBranchForCurrentUser(id);

        String branchName = normalizeBranchName(branchDTO.getName());

        validateBranchName(
                branchName,
                branch.getStore().getId(),
                branch.getId()
        );


        branchMapper.updateEntityFromDTO(branchDTO, branch);

        branch.setName(branchName);

        Branch updatedBranch = branchRepository.save(branch);

        BranchDTO dto = branchMapper.toDTO(updatedBranch);
        sortWorkingDays(dto);

        return dto;
    }

    // GET ALL BRANCHES BY STORE
    @Override
    @Transactional(readOnly = true)
    public List<BranchDTO> getAllBranchesByStoreId(Long storeId) throws AccessDeniedException {

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Store not found")
                );

        branchAuthorization.requireStoreAccess(store);

        return branchRepository.findByStore_Id(storeId)
                .stream()
                .map(branch -> {
                    BranchDTO dto = branchMapper.toDTO(branch);
                    sortWorkingDays(dto);
                    return dto;
                })
                .toList();
    }

    // GET BRANCH BY ID
    @Override
    @Transactional(readOnly = true)
    public BranchDTO getBranchById(Long id) throws AccessDeniedException {

        Branch branch = findBranchForCurrentUser(id);

        BranchDTO dto = branchMapper.toDTO(branch);
        sortWorkingDays(dto);
        return dto;
    }

    // DELETE BRANCH (SOFT DELETE)
    @Override
    public void deleteBranch(Long id) throws AccessDeniedException {

        Branch branch = findBranchForCurrentUser(id);

        branch.setStatus(BranchStatus.INACTIVE);
    }

    // RESOLVE STORE FOR BRANCH CREATION
    private Store resolveStoreForCreation(User user, Long requestedStoreId) throws AccessDeniedException {

        if (user.getRole() == UserRole.ROLE_ADMIN) {

            if (requestedStoreId == null) {
                throw new UserException(
                        "Store ID is required for super admin"
                );
            }

            return storeRepository.findById(requestedStoreId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Store not found")
                    );
        }

        if (user.getRole() == UserRole.ROLE_STORE_ADMIN) {

            // A store admin can create branches only in their own store.
            // Do not trust the store ID sent by the client.
            return storeRepository.findByStoreAdminId(user.getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Store not found")
                    );
        }

        throw new AccessDeniedException(
                "You are not authorized to create branches"
        );
    }

    // FIND BRANCH AND CHECK ACCESS
    private Branch findBranchForCurrentUser(Long branchId) throws AccessDeniedException {

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Branch not found")
                );

        branchAuthorization.requireBranchAccess(branch);

        return branch;
    }

    // NORMALIZE BRANCH NAME
    private String normalizeBranchName(String name) {

        if (name == null || name.isBlank()) {
            throw new UserException("Branch name is required");
        }

        return name.trim();
    }

    // VALIDATE DUPLICATE BRANCH NAME
    private void validateBranchName(
            String name,
            Long storeId,
            Long branchId) {

        boolean exists = branchId == null
                ? branchRepository.existsByNameAndStore_Id(name, storeId)
                : branchRepository.existsByNameAndStore_IdAndIdNot(
                name,
                storeId,
                branchId
        );

        if (exists) {
            throw new UserException(
                    "A branch with this name already exists in your store"
            );
        }
    }
    private void sortWorkingDays(BranchDTO dto){
        if(dto.getWorkingDays() != null){
            dto.getWorkingDays().sort(Comparator.comparing(DayOfWeek::valueOf));
        }
    }
}

