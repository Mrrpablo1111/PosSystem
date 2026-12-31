
package com.sh.sh.pos.system.inventory.service;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.MovementType;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryNotFoundException;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryValidationException;
import com.sh.sh.pos.system.inventory.dto.response.InventoryTransactionDTO;
import com.sh.sh.pos.system.inventory.mapper.InventoryTransactionMapper;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.model.InventoryTransaction;
import com.sh.sh.pos.system.inventory.repository.InventoryTransactionRepository;
import com.sh.sh.pos.system.security.authorization.BranchAuthorization;
import com.sh.sh.pos.system.user.model.User;

import lombok.RequiredArgsConstructor;

import static com.sh.sh.pos.system.common.constant.PaginationConstants.MAX_PAGE_SIZE;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryTransactionServiceImpl
        implements InventoryTransactionService {

    private final InventoryTransactionRepository transactionRepository;
    private final InventoryTransactionMapper transactionMapper;
    private final InventoryValidationService inventoryValidationService;
    private final BranchAuthorization branchAuthorization;

    // =========================================================
    // WRITE: Create an immutable inventory ledger entry
    // =========================================================

    @Override
    @Transactional
    public InventoryTransaction recordTransaction(
            Inventory inventory,
            int quantityDelta,
            MovementType type,
            BigDecimal unitCost,
            String referenceType,
            Long referenceId,
            Long referenceLineId,
            User performedBy,
            String reason) {

        inventoryValidationService.validateInventoryExists(inventory);

        validateTransactionInput(
                quantityDelta,
                type,
                unitCost,
                referenceType,
                referenceId,
                referenceLineId
        );

        validateInventoryRelationships(inventory);

        InventoryTransaction transaction =
                InventoryTransaction.builder()
                        .product(inventory.getProduct())
                        .productVariant(inventory.getProductVariant())
                        .branch(inventory.getBranch())
                        .warehouse(inventory.getWarehouse())
                        .quantity(quantityDelta)
                        .unitCost(unitCost)
                        .type(type)
                        .referenceType(normalizeReferenceType(referenceType))
                        .referenceId(referenceId)
                        .referenceLineId(referenceLineId)
                        .performedBy(performedBy)
                        .note(reason == null || reason.isBlank()
                                ? null
                                : reason.trim())
                        .build();

        return transactionRepository.save(transaction);
    }

    // =========================================================
    // READ: Paginated transaction history
    // =========================================================

    @Override
    public Page<InventoryTransactionDTO> getAll(
            int page,
            int size) throws AccessDeniedException {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return Page.empty(pageable);
        }

        return transactionRepository
                .findAllByAuthorizedBranches(branchIds, pageable)
                .map(transactionMapper::toDTO);
    }

    // =========================================================
    // READ: Transaction by ID
    // =========================================================

    @Override
    public InventoryTransactionDTO getById(
            Long id) throws AccessDeniedException {

        validateId(id, "Transaction ID");

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            throw new InventoryNotFoundException(
                    "Inventory transaction not found: " + id
            );
        }

        InventoryTransaction transaction =
                transactionRepository
                        .findByIdAndAuthorizedBranches(id, branchIds)
                        .orElseThrow(() ->
                                new InventoryNotFoundException(
                                        "Inventory transaction not found: " + id
                                )
                        );

        return transactionMapper.toDTO(transaction);
    }

    // =========================================================
    // READ: Transactions by product
    // =========================================================

    @Override
    public List<InventoryTransactionDTO> getByProduct(
            Long productId) throws AccessDeniedException {

        validateId(productId, "Product ID");

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return List.of();
        }

        return transactionMapper.toDTOList(
                transactionRepository.findByAuthorizedBranchesAndProduct(
                        branchIds,
                        productId
                )
        );
    }

    // =========================================================
    // READ: Transactions by warehouse
    // =========================================================

    @Override
    public List<InventoryTransactionDTO> getByWarehouse(
            Long warehouseId) throws AccessDeniedException {

        validateId(warehouseId, "Warehouse ID");

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return List.of();
        }

        return transactionMapper.toDTOList(
                transactionRepository.findByAuthorizedBranchesAndWarehouse(
                        branchIds,
                        warehouseId
                )
        );
    }

    // =========================================================
    // READ: Transactions by product and warehouse
    // =========================================================

    @Override
    public List<InventoryTransactionDTO> getByProductAndWarehouse(
            Long productId,
            Long warehouseId) throws AccessDeniedException {

        validateId(productId, "Product ID");
        validateId(warehouseId, "Warehouse ID");

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return List.of();
        }

        return transactionMapper.toDTOList(
                transactionRepository
                        .findByAuthorizedBranchesAndProductAndWarehouse(
                                branchIds,
                                productId,
                                warehouseId
                        )
        );
    }

    // =========================================================
    // READ: Transactions by reference
    // =========================================================

    @Override
    public List<InventoryTransactionDTO> getByReference(
            String referenceType,
            Long referenceId) throws AccessDeniedException {

        if (referenceType == null || referenceType.isBlank()) {
            throw new InventoryValidationException(
                    "Reference type is required"
            );
        }
        String normalizedReferenceType =
                normalizeReferenceType(referenceType);

        validateId(referenceId, "Reference ID");

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return List.of();
        }

        return transactionMapper.toDTOList(
                transactionRepository.findByAuthorizedBranchesAndReference(
                        branchIds,
                        normalizedReferenceType,
                        referenceId
                )
        );
    }

    // =========================================================
    // READ: Transactions by date range
    // =========================================================

    @Override
    public List<InventoryTransactionDTO> getByDateRange(
            LocalDate from,
            LocalDate to) throws AccessDeniedException {

        validateDateRange(from, to);

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return List.of();
        }

        return transactionMapper.toDTOList(
                transactionRepository.findByAuthorizedBranchesAndDateRange(
                        branchIds,
                        from.atStartOfDay(),
                        to.plusDays(1).atStartOfDay()
                )
        );
    }

    // =========================================================
    // READ: Ledger-derived net quantity
    // =========================================================

    @Override
    public Long getNetQuantity(
            Long productId,
            Long variantId,
            Long warehouseId) throws AccessDeniedException {

        validateId(productId, "Product ID");
        validateId(warehouseId, "Warehouse ID");

        if (variantId != null) {
            validateId(variantId, "Variant ID");
        }

        List<Long> branchIds = getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return 0L;
        }

        return transactionRepository.sumNetQuantity(
                branchIds,
                productId,
                variantId,
                warehouseId
        );
    }

    // =========================================================
    // AUTHORIZATION
    // =========================================================

    private List<Long> getAuthorizedBranchIds()
            throws AccessDeniedException {

        List<Long> branchIds =
                branchAuthorization.getAuthorizedBranchIds();

        if (branchIds == null || branchIds.isEmpty()) {
            return List.of();
        }

        return branchIds.stream()
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .toList();
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    private void validateTransactionInput(
            int quantityDelta,
            MovementType type,
            BigDecimal unitCost,
            String referenceType,
            Long referenceId,
            Long referenceLineId) {

        if (quantityDelta == 0) {
            throw new InventoryValidationException(
                    "Transaction quantity cannot be zero"
            );
        }

        if (type == null) {
            throw new InventoryValidationException(
                    "Movement type is required"
            );
        }

        if (referenceType == null || referenceType.isBlank()) {
            throw new InventoryValidationException(
                    "Reference type is required"
            );
        }

        validateId(referenceId, "Reference ID");

        if (referenceLineId != null) {
            validateId(referenceLineId, "Reference line ID");
        }

        if (unitCost != null && unitCost.signum() < 0) {
            throw new InventoryValidationException(
                    "Unit cost cannot be negative"
            );
        }
    }

    private void validateInventoryRelationships(Inventory inventory) {

        if (inventory.getProduct() == null
                || inventory.getBranch() == null
                || inventory.getWarehouse() == null) {

            throw new InventoryValidationException(
                    "Inventory product, branch and warehouse are required"
            );
        }

        if (inventory.getWarehouse().getBranch() == null
                || !Objects.equals(
                inventory.getWarehouse().getBranch().getId(),
                inventory.getBranch().getId()
        )) {

            throw new InventoryValidationException(
                    "Inventory warehouse does not belong to its branch"
            );
        }

        if (inventory.getBranch().getStore() == null
                || inventory.getProduct().getStore() == null
                || !Objects.equals(
                inventory.getBranch().getStore().getId(),
                inventory.getProduct().getStore().getId()
        )) {

            throw new InventoryValidationException(
                    "Inventory product does not belong to its branch store"
            );
        }

        if (inventory.getProductVariant() != null
                && (inventory.getProductVariant().getProduct() == null
                || !Objects.equals(
                inventory.getProductVariant().getProduct().getId(),
                inventory.getProduct().getId()
        ))) {

            throw new InventoryValidationException(
                    "Inventory variant does not belong to its product"
            );
        }
    }

    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new InventoryValidationException(
                    fieldName + " must be greater than zero"
            );
        }
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new InventoryValidationException(
                    "Page cannot be negative"
            );
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InventoryValidationException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE
            );
        }
    }

    private void validateDateRange(LocalDate from, LocalDate to) {

        if (from == null || to == null) {
            throw new InventoryValidationException(
                    "Start date and end date are required"
            );
        }

        if (from.isAfter(to)) {
            throw new InventoryValidationException(
                    "Start date cannot be after end date"
            );
        }

        if (to.equals(LocalDate.MAX)) {
            throw new InventoryValidationException(
                    "End date is outside the supported date range"
            );
        }
    }

    private String normalizeReferenceType(String referenceType) {

        if (referenceType == null || referenceType.isBlank()) {
            throw new InventoryValidationException(
                    "Reference type is required"
            );
        }

        String normalized = referenceType.trim().toUpperCase(
                java.util.Locale.ROOT
        );

        if (normalized.length() > 30) {
            throw new InventoryValidationException(
                    "Reference type is too long"
            );
        }

        return normalized;
    }
}
