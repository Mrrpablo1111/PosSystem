
package com.sh.sh.pos.system.inventory.adjustment.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.sh.sh.pos.system.exception.inventoryexception.InventoryValidationException;
import org.springframework.context.ApplicationEventPublisher;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.domain.InventoryAdjustmentStatus;
import com.sh.sh.pos.system.domain.MovementType;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryNotFoundException;
import com.sh.sh.pos.system.inventory.adjustment.dto.request.AddInventoryAdjustmentLineRequest;
import com.sh.sh.pos.system.inventory.adjustment.dto.request.CreateInventoryAdjustmentRequest;
import com.sh.sh.pos.system.inventory.adjustment.dto.request.RejectInventoryAdjustmentRequest;
import com.sh.sh.pos.system.inventory.adjustment.dto.request.UpdateInventoryAdjustmentLineRequest;
import com.sh.sh.pos.system.inventory.adjustment.dto.response.InventoryAdjustmentResponse;
import com.sh.sh.pos.system.inventory.adjustment.mapper.InventoryAdjustmentMapper;
import com.sh.sh.pos.system.inventory.adjustment.model.InventoryAdjustment;
import com.sh.sh.pos.system.inventory.adjustment.model.InventoryAdjustmentLine;
import com.sh.sh.pos.system.inventory.adjustment.repository.InventoryAdjustmentRepository;
import com.sh.sh.pos.system.inventory.adjustment.service.InventoryAdjustmentService;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.repository.InventoryRepository;
import com.sh.sh.pos.system.inventory.service.InventoryTransactionService;
import com.sh.sh.pos.system.inventory.service.InventoryValidationService;
import com.sh.sh.pos.system.inventory.service.MovementTypeValidationService;
import com.sh.sh.pos.system.inventory.service.event.InventoryLowStockEvent;
import com.sh.sh.pos.system.inventory.service.event.InventoryUpdatedEvent;
import com.sh.sh.pos.system.security.authorization.BranchAuthorization;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.warehouse.repository.WarehouseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryAdjustmentServiceImpl
        implements InventoryAdjustmentService {

    private final InventoryAdjustmentRepository adjustmentRepository;
    private final InventoryRepository inventoryRepository;
    private final BranchRepository branchRepository;
    private final WarehouseRepository warehouseRepository;

    private final InventoryAdjustmentMapper adjustmentMapper;
    private final InventoryValidationService validationService;
    private final InventoryTransactionService inventoryTransactionService;
    private final MovementTypeValidationService movementTypeValidationService;

    private final BranchAuthorization branchAuthorization;
    private final SecurityUtil securityUtil;
    private final ApplicationEventPublisher eventPublisher;

    // =========================================================
    // CREATE ADJUSTMENT
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse createAdjustment(
            CreateInventoryAdjustmentRequest request) {

        Objects.requireNonNull(request, "Adjustment request is required");

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Branch not found: " + request.getBranchId()));

        securityUtil.checkAuthority(branch);

        Warehouse warehouse = warehouseRepository.findById(
                request.getWarehouseId()
        ).orElseThrow(() -> new InventoryNotFoundException(
                "Warehouse not found: " + request.getWarehouseId()));

        securityUtil.checkAuthority(warehouse.getBranch());

        validateWarehouseForBranch(warehouse, branch);

        validationService.validateWarehouseActive(warehouse);

        User currentUser = securityUtil.getCurrentUser();

        String adjustmentNumber = generateAdjustmentNumber(branch.getId());

        InventoryAdjustment adjustment = new InventoryAdjustment(
                adjustmentNumber,
                branch,
                warehouse,
                request.getReason().trim(),
                normalizeText(request.getNote()),
                currentUser
        );

        return adjustmentMapper.toResponse(
                adjustmentRepository.save(adjustment)
        );
    }

    // =========================================================
    // ADD LINE
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse addLine(
            Long adjustmentId,
            AddInventoryAdjustmentLineRequest request) {

        Objects.requireNonNull(request, "Adjustment line request is required");

        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        requireDraft(adjustment);

        Inventory inventory = findInventoryForUpdate(
                request.getInventoryId()
        );

        securityUtil.checkAuthority(inventory);

        validateInventoryForAdjustment(inventory, adjustment);

        validationService.validateInventoryState(inventory);

        InventoryAdjustmentLine line = new InventoryAdjustmentLine(
                inventory,
                inventory.getQuantity(),
                request.getCountedQuantity(),
                normalizeText(request.getLineReason())
        );

        adjustment.addLine(line);

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // UPDATE LINE
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse updateLine(
            Long adjustmentId,
            Long lineId,
            UpdateInventoryAdjustmentLineRequest request) {

        Objects.requireNonNull(request, "Update request is required");

        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        requireDraft(adjustment);

        InventoryAdjustmentLine line = findLine(
                adjustment,
                lineId
        );

        line.updateCount(
                request.getCountedQuantity(),
                normalizeText(request.getLineReason())
        );

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // REMOVE LINE
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse removeLine(
            Long adjustmentId,
            Long lineId) {

        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        requireDraft(adjustment);

        InventoryAdjustmentLine line = findLine(
                adjustment,
                lineId
        );

        adjustment.removeLine(line);

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // SUBMIT
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse submitAdjustment(
            Long adjustmentId) {

        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        adjustment.submit(securityUtil.getCurrentUser());

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // APPROVE
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse approveAdjustment(
            Long adjustmentId) {

        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        adjustment.approve(securityUtil.getCurrentUser());

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // REJECT
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse rejectAdjustment(
            Long adjustmentId,
            RejectInventoryAdjustmentRequest request) {

        Objects.requireNonNull(request, "Reject request is required");

        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        adjustment.reject(
                securityUtil.getCurrentUser(),
                request.getRejectionReason().trim()
        );

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // POST ADJUSTMENT
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse postAdjustment(Long adjustmentId) {

        // 1. Lock adjustment header
        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        // 2. Validate workflow status
        if (adjustment.getStatus() != InventoryAdjustmentStatus.APPROVED) {
            throw new InventoryValidationException(
                    "Only approved adjustments can be posted"
            );
        }

        if (adjustment.getLines() == null || adjustment.getLines().isEmpty()) {
            throw new InventoryValidationException(
                    "Adjustment must contain at least one line"
            );
        }

        User currentUser = securityUtil.getCurrentUser();

        // 3. Sort lines to ensure consistent lock order
        List<InventoryAdjustmentLine> lines =
                adjustment.getLines().stream()
                        .sorted(Comparator.comparing(
                                line -> line.getInventory().getId()
                        ))
                        .toList();

        // 4. Lock each inventory exactly once
        Map<Long, Inventory> lockedInventories = new LinkedHashMap<>();

        for (InventoryAdjustmentLine line : lines) {

            Long inventoryId = line.getInventory().getId();

            Inventory inventory = findInventoryForUpdate(inventoryId);

            validateInventoryForAdjustment(inventory, adjustment);

            // Ensure inventory has not changed since the count
            if (inventory.getQuantity() != line.getSystemQuantity()) {
                throw new InventoryValidationException(
                        "Inventory quantity changed after counting. "
                                + "Please recount inventory ID: " + inventoryId
                );
            }

            // Validate adjustment calculation
            int expectedDelta = Math.subtractExact(
                    line.getCountedQuantity(),
                    line.getSystemQuantity()
            );

            if (expectedDelta != line.getAdjustmentQuantity()) {
                throw new InventoryValidationException(
                        "Invalid adjustment quantity for inventory ID: "
                                + inventoryId
                );
            }

            if (expectedDelta == 0) {
                throw new InventoryValidationException(
                        "Zero adjustment quantity is not allowed"
                );
            }

            movementTypeValidationService.validateQuantityDirection(
                    expectedDelta,
                    MovementType.ADJUSTMENT
            );

            // Keep the locked entity for the next step
            lockedInventories.put(inventoryId, inventory);
        }

        // 5. Apply adjustments using the already-locked entities
        for (InventoryAdjustmentLine line : lines) {

            Long inventoryId = line.getInventory().getId();

            Inventory inventory = lockedInventories.get(inventoryId);

            int delta = line.getAdjustmentQuantity();

            int previousAvailable = inventory.getAvailableQuantity();

            int previousReorderLevel = inventory.getReorderLevel();

            // Update physical stock
            inventory.applyAdjustment(delta);

            inventoryRepository.save(inventory);

            // Record inventory ledger transaction
            inventoryTransactionService.recordTransaction(
                    inventory,
                    delta,
                    MovementType.ADJUSTMENT,
                    null,
                    "ADJUSTMENT",
                    adjustment.getId(),
                    line.getId(),
                    currentUser,
                    line.getLineReason() != null
                            ? line.getLineReason()
                            : adjustment.getReason()
            );

            // Publish stock events
            publishInventoryEvents(
                    inventory,
                    previousAvailable,
                    previousReorderLevel
            );
        }

        // 6. Complete workflow
        adjustment.post(currentUser);

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // CANCEL
    // =========================================================

    @Override
    @Transactional
    public InventoryAdjustmentResponse cancelAdjustment(
            Long adjustmentId) {

        InventoryAdjustment adjustment =
                findAdjustmentForUpdate(adjustmentId);

        adjustment.cancel();

        adjustmentRepository.save(adjustment);

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // GET BY ID
    // =========================================================

    @Override
    public InventoryAdjustmentResponse getAdjustmentById(
            Long adjustmentId) {

        List<Long> branchIds =
                branchAuthorization.getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            throw new InventoryNotFoundException(
                    "Inventory adjustment not found: " + adjustmentId
            );
        }

        InventoryAdjustment adjustment = adjustmentRepository
                .findByIdAndBranch_IdIn(adjustmentId, branchIds)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory adjustment not found: " + adjustmentId
                ));

        return adjustmentMapper.toResponse(adjustment);
    }

    // =========================================================
    // GET BY BRANCH
    // =========================================================

    @Override
    public List<InventoryAdjustmentResponse> getAdjustmentsByBranch(
            Long branchId) {

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Branch not found: " + branchId
                ));

        securityUtil.checkAuthority(branch);

        return adjustmentMapper.toResponseList(
                adjustmentRepository
                        .findAllByBranch_IdOrderByCreatedAtDesc(branchId)
        );
    }

    // =========================================================
    // PRIVATE HELPERS
    // =========================================================

    private InventoryAdjustment findAdjustmentForUpdate(
            Long adjustmentId) {

        Objects.requireNonNull(
                adjustmentId,
                "Adjustment ID is required"
        );

        List<Long> branchIds =
                branchAuthorization.getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            throw new InventoryNotFoundException(
                    "Inventory adjustment not found: " + adjustmentId
            );
        }

        return adjustmentRepository
                .findByIdAndAuthorizedBranchesForUpdate(
                        adjustmentId,
                        branchIds
                )
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory adjustment not found: " + adjustmentId
                ));
    }

    private Inventory findInventoryForUpdate(Long inventoryId) {

        Objects.requireNonNull(
                inventoryId,
                "Inventory ID is required"
        );

        List<Long> branchIds =
                branchAuthorization.getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            throw new InventoryNotFoundException(
                    "Inventory not found: " + inventoryId
            );
        }

        return inventoryRepository
                .findByIdAndAuthorizedBranchesForUpdate(
                        inventoryId,
                        branchIds
                )
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found: " + inventoryId
                ));
    }

    private InventoryAdjustmentLine findLine(
            InventoryAdjustment adjustment,
            Long lineId) {

        return adjustment.getLines().stream()
                .filter(line -> line.getId().equals(lineId))
                .findFirst()
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Adjustment line not found: " + lineId
                ));
    }

    private void requireDraft(InventoryAdjustment adjustment) {

        if (adjustment.getStatus() != InventoryAdjustmentStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft adjustments can be modified"
            );
        }
    }

    private void validateWarehouseForBranch(
            Warehouse warehouse,
            Branch branch) {

        if (warehouse.getBranch() == null
                || !Objects.equals(
                warehouse.getBranch().getId(),
                branch.getId())) {

            throw new IllegalArgumentException(
                    "Warehouse does not belong to the specified branch"
            );
        }
    }

    private void validateInventoryForAdjustment(
            Inventory inventory,
            InventoryAdjustment adjustment) {

        if (!Objects.equals(
                inventory.getBranch().getId(),
                adjustment.getBranch().getId())) {

            throw new IllegalArgumentException(
                    "Inventory does not belong to the adjustment branch"
            );
        }

        if (!Objects.equals(
                inventory.getWarehouse().getId(),
                adjustment.getWarehouse().getId())) {

            throw new IllegalArgumentException(
                    "Inventory does not belong to the adjustment warehouse"
            );
        }
    }

    private String generateAdjustmentNumber(Long branchId) {

        String date = LocalDate.now().format(
                DateTimeFormatter.BASIC_ISO_DATE
        );

        String number;

        do {
            number = "ADJ-%d-%s-%s".formatted(
                    branchId,
                    date,
                    UUID.randomUUID()
                            .toString()
                            .substring(0, 8)
                            .toUpperCase()
            );
        } while (adjustmentRepository
                .existsByAdjustmentNumberAndBranch_Id(
                        number,
                        branchId
                ));

        return number;
    }

    private String normalizeText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private void publishInventoryEvents(
            Inventory inventory,
            int previousAvailable,
            int previousReorderLevel) {

        int currentAvailable = inventory.getAvailableQuantity();
        int currentReorderLevel = inventory.getReorderLevel();

        eventPublisher.publishEvent(new InventoryUpdatedEvent(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getWarehouse().getId(),
                inventory.getBranch().getId(),
                inventory.getQuantity(),
                inventory.getReservedQuantity(),
                currentAvailable
        ));

        boolean crossedIntoLowStock =
                previousAvailable > previousReorderLevel
                        && currentAvailable <= currentReorderLevel;

        if (crossedIntoLowStock) {
            eventPublisher.publishEvent(new InventoryLowStockEvent(
                    inventory.getId(),
                    inventory.getProduct().getId(),
                    inventory.getWarehouse().getId(),
                    inventory.getBranch().getId(),
                    previousAvailable,
                    currentAvailable,
                    currentReorderLevel
            ));
        }
    }
}
