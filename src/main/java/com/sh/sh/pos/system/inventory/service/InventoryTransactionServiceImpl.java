package com.sh.sh.pos.system.inventory.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.sh.sh.pos.system.domain.MovementType;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryValidationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.inventoryexception.InventoryNotFoundException;
import com.sh.sh.pos.system.inventory.mapper.InventoryTransactionMapper;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.model.InventoryTransaction;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.inventory.dto.response.InventoryTransactionDTO;
import com.sh.sh.pos.system.inventory.repository.InventoryTransactionRepository;

import static com.sh.sh.pos.system.common.constant.PaginationConstants.MAX_PAGE_SIZE;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryTransactionServiceImpl implements InventoryTransactionService {

    private final InventoryTransactionRepository transactionRepository;
    private final InventoryTransactionMapper transactionMapper;
    private final InventoryValidationService inventoryValidationService;

    // ═══════════════════════════════════════════════════════════════════
    // Write — internal callers only (GoodsReceiptService, etc.)
    // ═══════════════════════════════════════════════════════════════════
    @Override
    public InventoryTransaction recordTransaction(Inventory inventory,
                                                  int beforeQuantity,
                                                  int afterQuantity,
                                                  MovementType type,
                                                  BigDecimal unitCost,
                                                  String referenceType,
                                                  Long referenceId,
                                                  User performedBy,
                                                  String reason) {
        inventoryValidationService.validateInventoryExists(inventory);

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

        if (beforeQuantity < 0 || afterQuantity < 0) {
            throw new InventoryValidationException(
                    "Inventory quantities cannot be negative"
            );
        }

        int difference = afterQuantity - beforeQuantity;

        if (difference == 0) {
            throw new InventoryValidationException(
                    "Transaction quantity cannot be zero"
            );
        }

        InventoryTransaction transaction =
                InventoryTransaction.builder()
                        .product(inventory.getProduct())
                        .productVariant(inventory.getProductVariant())
                        .branch(inventory.getBranch())
                        .warehouse(inventory.getWarehouse())
                        .quantity(difference)
                        .unitCost(unitCost)
                        .type(type)
                        .referenceType(referenceType)
                        .referenceId(referenceId)
                        .performedBy(performedBy)
                        .note(reason)
                        .build();

        return transactionRepository.save(transaction);
    }


    // ═══════════════════════════════════════════════════════════════════
    // Read — InventoryTransactionController
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public List<InventoryTransactionDTO> getAll(int page, int size) {
        validatePagination(page, size);

        var transactions = transactionRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                .getContent();

        return transactionMapper.toDTOList(transactions);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryTransactionDTO getById(Long id) {
        if (id == null) {
            throw new InventoryValidationException(
                    "Transaction ID is required"
            );
        }
        InventoryTransaction transaction = transactionRepository.findById(id).orElseThrow(
                () -> new InventoryNotFoundException("Inventory transaction not found:" + id));
        return transactionMapper.toDTO(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryTransactionDTO> getByProduct(Long productId) {
        validateId(productId, "Product ID");
        return transactionMapper.toDTOList(transactionRepository.findByProduct_IdOrderByCreatedAtDesc(productId));
    }

    @Override
    public List<InventoryTransactionDTO> getByWarehouse(Long warehouseId) {
        validateId(warehouseId, "Warehouse ID");
        return transactionMapper.toDTOList(
                transactionRepository.findByWarehouse_IdOrderByCreatedAtDesc(warehouseId));
    }

    @Override
    public List<InventoryTransactionDTO> getByProductAndWarehouse(Long productId, Long warehouseId) {
        validateId(productId, "Product ID");
        validateId(warehouseId, "Warehouse ID");
        return transactionMapper.toDTOList(
                transactionRepository.findByProduct_IdAndWarehouse_IdOrderByCreatedAtDesc(productId, warehouseId));
    }

    @Override
    public List<InventoryTransactionDTO> getByReference(String referenceType, Long referenceId) {
        if (referenceType == null || referenceType.isBlank()) {
            throw new InventoryValidationException(
                    "Reference type is required"
            );
        }
        validateId(referenceId, "Reference ID");
        return transactionMapper.toDTOList(
                transactionRepository.findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(referenceType, referenceId));
    }

    @Override
    public List<InventoryTransactionDTO> getByDateRange(LocalDate from, LocalDate to) {
        validateDateRange(from, to);
        return transactionMapper.toDTOList(
                transactionRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(from.atStartOfDay(), to.plusDays(1).atStartOfDay()));
    }

    @Override
    @Transactional(readOnly = true)
    public Long getNetQuantity(Long productId, Long variantId, Long warehouseId) {
        validateId(productId, "Product ID");
        validateId(warehouseId, "Warehouse ID");
        return transactionRepository.sumNetQuantity(productId, variantId, warehouseId);
    }


    //Validation
    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new InventoryValidationException(
                    fieldName + " must be greater than zero"
            );
        }
    }

    private void validateInventory(Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory cannot be null");
        }
        if (inventory.getProduct() == null) {
            throw new IllegalArgumentException("Inventory Product is required");
        }
        if (inventory.getWarehouse() == null) {
            throw new IllegalArgumentException("Inventory Warehouse is required");
        }

    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Page size must be between 1" + MAX_PAGE_SIZE);
        }
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }
    }
}