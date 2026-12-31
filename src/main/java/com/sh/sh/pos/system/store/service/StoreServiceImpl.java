package com.sh.sh.pos.system.store.service;

import java.util.List;
import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.StoreStatus;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.employee.dto.request.CreateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;
import com.sh.sh.pos.system.employee.service.EmployeeService;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.security.authorization.StoreAuthorization;
import com.sh.sh.pos.system.security.permission.RolePermissions;
import com.sh.sh.pos.system.store.dto.StoreDTO;
import com.sh.sh.pos.system.store.mapper.StoreMapper;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.store.model.StoreType;
import com.sh.sh.pos.system.store.repository.StoreRepository;
import com.sh.sh.pos.system.store.repository.StoreTypeRepository;
import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.user.mapper.UserMapper;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;
import com.sh.sh.pos.system.user.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreRepository storeRepository;
    private final StoreTypeRepository storeTypeRepository;
    private final UserRepository userRepository;

    private final UserService userService;
    private final StoreAuthorization storeAuthorization;
    private final EmployeeService employeeService;

    private final StoreMapper storeMapper;
    private final UserMapper userMapper;

    // --------------------------------------------------
    // CREATE STORE
    // --------------------------------------------------

    @Override
    @Transactional
    public StoreDTO createStore(StoreDTO storeDTO, User requestedStoreAdmin) {

        validateStoreRequest(storeDTO);

        if (requestedStoreAdmin == null || requestedStoreAdmin.getId() == null) {
            throw new UserException("Store admin is required");
        }

        User currentUser = getCurrentUser();

        boolean isSuperAdmin = storeAuthorization.isSuperAdmin(currentUser);

        boolean isCreatingForSelf = Objects.equals(
                currentUser.getId(),
                requestedStoreAdmin.getId()
        );

        if (!isCreatingForSelf && !isSuperAdmin) {
            throw new AccessDeniedException(
                    "You cannot create a store for another user"
            );
        }

        // Load the managed user instead of trusting a detached entity.
        User storeAdmin = userRepository.findById(requestedStoreAdmin.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Store admin not found"
                ));

        if (storeAdmin.getRole() != UserRole.ROLE_STORE_ADMIN) {
            throw new UserException(
                    "The selected user does not have the store admin role"
            );
        }

        // Business rule: one store per store admin.
        if (storeRepository.findByStoreAdminId(storeAdmin.getId()).isPresent()) {
            throw new UserException("This user already owns a store");
        }

        StoreType storeType = findActiveStoreType(storeDTO.getStoreTypeId());

        // Map simple fields only.
        Store store = storeMapper.toEntity(storeDTO, storeAdmin);

        // Set relationships and business-controlled fields here.
        store.setStoreAdmin(storeAdmin);
        store.setStoreType(storeType);

        Store savedStore = storeRepository.save(store);

        // Maintain the bidirectional relationship.
        storeAdmin.setStore(savedStore);

        log.info(
                "Store created successfully. Store ID: {}, Admin ID: {}",
                savedStore.getId(),
                storeAdmin.getId()
        );

        return storeMapper.toDTO(savedStore);
    }

    // --------------------------------------------------
    // GET STORE BY ID
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public StoreDTO getStoreById(Long id) {

        User currentUser = getCurrentUser();
        Store store = findStoreOrThrow(id);

        storeAuthorization.requirePermission(
                currentUser,
                RolePermissions.STORE_VIEW
        );

        requireStoreAccess(currentUser, store);

        return storeMapper.toDTO(store);
    }

    // --------------------------------------------------
    // GET ALL STORES - SUPER ADMIN
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<StoreDTO> getAllStores(StoreStatus status) {

        User currentUser = getCurrentUser();

        storeAuthorization.requireSuperAdmin(currentUser);

        List<Store> stores = status == null
                ? storeRepository.findAll()
                : storeRepository.findByStatus(status);

        return stores.stream()
                .map(storeMapper::toDTO)
                .toList();
    }

    // --------------------------------------------------
    // GET STORE BY CURRENT STORE ADMIN
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public StoreDTO getStoreByAdminId() {

        User currentUser = getCurrentUser();

        Store store = storeRepository
                .findByStoreAdminId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No store found for the current store admin"
                ));

        return storeMapper.toDTO(store);
    }

    // --------------------------------------------------
    // UPDATE STORE
    // --------------------------------------------------

    @Override
    @Transactional
    public StoreDTO updateStore(Long id, StoreDTO storeDTO) {

        if (storeDTO == null) {
            throw new UserException("Store information is required");
        }

        User currentUser = getCurrentUser();
        Store store = findStoreOrThrow(id);

        storeAuthorization.requirePermission(
                currentUser,
                RolePermissions.STORE_UPDATE
        );

        storeAuthorization.requireStoreOwnerOrSuperAdmin(
                currentUser,
                store
        );

        // The mapper must update only permitted ordinary fields.
        // It must not overwrite storeAdmin, status, or relationships.
        storeMapper.updateEntity(storeDTO, store);

        // Update store type only when a new ID is provided.
        if (storeDTO.getStoreTypeId() != null) {
            StoreType storeType = findActiveStoreType(
                    storeDTO.getStoreTypeId()
            );

            store.setStoreType(storeType);
        }

        Store updatedStore = storeRepository.save(store);

        log.info("Store updated successfully. Store ID: {}", id);

        return storeMapper.toDTO(updatedStore);
    }

    // --------------------------------------------------
    // DEACTIVATE STORE
    // --------------------------------------------------

    @Override
    @Transactional
    public void deactivateStore(Long id) {

        User currentUser = getCurrentUser();
        Store store = findStoreOrThrow(id);

        storeAuthorization.requirePermission(
                currentUser,
                RolePermissions.STORE_DELETE
        );

        storeAuthorization.requireStoreOwnerOrSuperAdmin(
                currentUser,
                store
        );

        if (store.getStatus() == StoreStatus.INACTIVE) {
            throw new UserException("Store is already inactive");
        }

        // Soft delete: retain store data and history.
        store.setStatus(StoreStatus.INACTIVE);

        log.info("Store deactivated successfully. Store ID: {}", id);
    }

    // --------------------------------------------------
    // ADD EMPLOYEE
    // --------------------------------------------------

    @Override
    @Transactional
    public EmployeeResponse addEmployee(
            Long storeId,
            CreateEmployeeRequest request
    ) {

        if (storeId == null) {
            throw new UserException("Store ID is required");
        }

        if (request == null) {
            throw new UserException("Employee information is required");
        }

        // EmployeeService is responsible for:
        // - verifying access to the store
        // - validating the employee role
        // - checking duplicate email and phone
        // - encoding the password
        // - assigning the employee to the correct store
        return employeeService.createStoreEmployee(request, storeId);
    }

    // --------------------------------------------------
    // GET STORE BY CURRENT EMPLOYEE
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public StoreDTO getStoreByEmployee() {

        User currentUser = getCurrentUser();

        if (currentUser.getStore() == null
                || currentUser.getStore().getId() == null) {
            throw new ResourceNotFoundException(
                    "The current user is not assigned to a store"
            );
        }

        Store store = findStoreOrThrow(currentUser.getStore().getId());

        storeAuthorization.requirePermission(
                currentUser,
                RolePermissions.STORE_VIEW
        );

        requireStoreAccess(currentUser, store);

        return storeMapper.toDTO(store);
    }

    // --------------------------------------------------
    // MODERATE STORE - SUPER ADMIN
    // --------------------------------------------------

    @Override
    @Transactional
    public StoreDTO moderateStore(Long id, StoreStatus status) {

        if (status == null) {
            throw new UserException("Store status is required");
        }

        User currentUser = getCurrentUser();

        storeAuthorization.requireSuperAdmin(currentUser);

        Store store = findStoreOrThrow(id);

        store.setStatus(status);

        log.info(
                "Store status updated. Store ID: {}, Status: {}",
                store.getId(),
                store.getStatus()
        );

        return storeMapper.toDTO(store);
    }

    // --------------------------------------------------
    // GET EMPLOYEES BY STORE
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getEmployeesByStore(Long storeId) {

        User currentUser = getCurrentUser();
        Store store = findStoreOrThrow(storeId);

        storeAuthorization.requirePermission(
                currentUser,
                RolePermissions.STORE_EMPLOYEE_MANAGE
        );

        requireStoreAccess(currentUser, store);

        return userRepository.findByStoreId(store.getId())
                .stream()
                .map(userMapper::toDTO)
                .toList();
    }

    // --------------------------------------------------
    // PRIVATE VALIDATION METHODS
    // --------------------------------------------------

    private void validateStoreRequest(StoreDTO storeDTO) {

        if (storeDTO == null) {
            throw new UserException("Store information is required");
        }

        if (storeDTO.getStoreTypeId() == null) {
            throw new UserException("Store type ID is required");
        }
    }

    // --------------------------------------------------
    // PRIVATE HELPER METHODS
    // --------------------------------------------------

    private User getCurrentUser() {

        User currentUser = userService.getCurrentUser();

        if (currentUser == null || currentUser.getId() == null) {
            throw new AccessDeniedException("Authentication is required");
        }

        return currentUser;
    }

    private Store findStoreOrThrow(Long id) {

        if (id == null) {
            throw new UserException("Store ID is required");
        }

        return storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Store not found with ID: " + id
                ));
    }

    private StoreType findActiveStoreType(Long storeTypeId) {

        if (storeTypeId == null) {
            throw new UserException("Store type ID is required");
        }

        StoreType storeType = storeTypeRepository.findById(storeTypeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Store type not found with ID: " + storeTypeId
                ));

        if (!storeType.isActive()) {
            throw new UserException(
                    "Cannot use an inactive store type"
            );
        }

        return storeType;
    }

    private void requireStoreAccess(User user, Store store) {

        if (storeAuthorization.isSuperAdmin(user)) {
            return;
        }

        boolean isOwner = store.getStoreAdmin() != null
                && Objects.equals(
                store.getStoreAdmin().getId(),
                user.getId()
        );

        boolean isStoreMember = user.getStore() != null
                && Objects.equals(
                user.getStore().getId(),
                store.getId()
        );

        if (!isOwner && !isStoreMember) {
            throw new AccessDeniedException(
                    "You do not have access to this store"
            );
        }
    }
}