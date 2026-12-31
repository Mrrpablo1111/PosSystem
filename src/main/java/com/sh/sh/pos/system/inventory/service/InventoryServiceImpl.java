package com.sh.sh.pos.system.inventory.service;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryNotFoundException;
import com.sh.sh.pos.system.inventory.dto.request.InventoryCreateRequest;
import com.sh.sh.pos.system.inventory.dto.request.InventoryUpdateRequest;
import com.sh.sh.pos.system.inventory.dto.response.InventoryDTO;
import com.sh.sh.pos.system.inventory.mapper.InventoryMapper;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.repository.InventoryRepository;
import com.sh.sh.pos.system.inventory.service.command.StockMovementCommand;
import com.sh.sh.pos.system.inventory.service.event.InventoryLowStockEvent;
import com.sh.sh.pos.system.inventory.service.event.InventoryUpdatedEvent;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;
import com.sh.sh.pos.system.security.authorization.BranchAuthorization;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final WarehouseRepository warehouseRepository;
    private final BranchRepository branchRepository;
    private final InventoryMapper inventoryMapper;
    private final InventoryValidationService validationService;
    private final InventoryCalculationService calculationService;
    private final ApplicationEventPublisher eventPublisher;
    private final SecurityUtil securityUtil;
    private final InventoryTransactionService inventoryTransactionService;
    private final BranchAuthorization branchAuthorization;
    private final MovementTypeValidationService movementTypeValidationService;

    // ═══════════════════════════════════════════════════════════════════
    // CRUD — matches your existing InventoryController exactly
    // ═══════════════════════════════════════════════════════════════════


    @Override
    @Transactional
    public InventoryDTO createInventory(InventoryCreateRequest request) {

        Objects.requireNonNull(request, "Inventory request is required");

        validateNonNegative(request.getReorderLevel(), "Reorder level");

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Branch not found: " + request.getBranchId()));

        // Check authorization immediately after loading the branch.
        securityUtil.checkAuthority(branch);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Product not found: " + request.getProductId()));

        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Warehouse not found: " + request.getWarehouseId()));

        ProductVariant variant = resolveVariant(request.getVariantId());

        // Validate active status.
        validationService.validateWarehouseActive(warehouse);
        validationService.validateProductActive(product);

        // Warehouse must belong to the selected branch.
        if (!warehouse.getBranch().getId().equals(branch.getId())) {
            throw new IllegalArgumentException(
                    "Warehouse does not belong to the specified branch");
        }

        // Product must belong to the branch's store.
        if (!product.getStore().getId().equals(branch.getStore().getId())) {
            throw new IllegalArgumentException(
                    "Product does not belong to the branch's store");
        }

        // Variant must belong to the selected product.
        if (variant != null) {
            validationService.validateVariantBelongsToProduct(
                    variant, product);
        }

        // Check for existing inventory.
        Optional<Inventory> existing =
                inventoryRepository.findByBranchAndProductAndVariantAndWarehouse(
                        branch.getId(),
                        product.getId(),
                        variant == null ? null : variant.getId(),
                        warehouse.getId()
                );

        if (existing.isPresent()) {
            throw new IllegalStateException(
                    "Inventory already exists for this product, variant and warehouse");
        }

        // Create inventory with zero stock.
        Inventory inventory = inventoryMapper.toEntity(
                request, branch, product, warehouse, variant);

        inventory.setQuantity(0);
        inventory.setReservedQuantity(0);
        inventory.setReorderLevel(
                request.getReorderLevel() == null
                        ? 0
                        : request.getReorderLevel()
        );

        inventory.setLowStockAlert(
                request.getLowStockAlert() == null
                        || request.getLowStockAlert()
        );

        Inventory saved = inventoryRepository.save(inventory);

        return inventoryMapper.toDTO(saved);
    }


    @Override
    @Transactional
    public InventoryDTO updateInventory(
            Long inventoryId,
            InventoryUpdateRequest request) {

        Objects.requireNonNull(request, "Inventory update request is required");

        Inventory inventory = findByIdForUpdate(inventoryId);
        securityUtil.checkAuthority(inventory);
        int previousAvailable = getAvailable(inventory);
        int previousReorderLevel = inventory.getReorderLevel();

        // Update reorder threshold
        if (request.getReorderLevel() != null) {
            validateNonNegative(request.getReorderLevel(), "Reorder level");
            inventory.setReorderLevel(request.getReorderLevel());
        }

        // Enable or disable low-stock notifications
        if (request.getLowStockAlert() != null) {
            inventory.setLowStockAlert(request.getLowStockAlert());
        }

        Inventory saved = inventoryRepository.save(inventory);

        // Publish events if stock status changes due to settings update.
        publishEvents(
                saved,
                previousAvailable,
                previousReorderLevel,
                getAvailable(saved),
                saved.getReorderLevel()
        );

        return inventoryMapper.toDTO(saved);
    }


    @Override
    public InventoryDTO getInventoryById(Long inventoryId) {
        Inventory inventory = findByIdOrThrow(inventoryId);

        securityUtil.checkAuthority(inventory);
        return inventoryMapper.toDTO(inventory);
    }

    @Override
    public List<InventoryDTO> getInventoryByProductId(Long productId) throws AccessDeniedException {
        Objects.requireNonNull(productId, "Product ID is required");

        List<Long> branchIds =
                branchAuthorization.getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            return List.of();
        }

        return inventoryMapper.toDTOList(
                inventoryRepository.findByBranch_IdInAndProduct_Id(
                        branchIds,
                        productId
                )
        );
    }

    @Override
    public List<InventoryDTO> getInventoryByBranch(Long branchId) throws AccessDeniedException {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Branch not found: " + branchId));

        securityUtil.checkAuthority(branch);

        return inventoryMapper.toDTOList(
                inventoryRepository.findByBranchId(branchId)
        );
    }

    @Override
    public List<InventoryDTO> getInventoryByWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Warehouse not found: " + warehouseId));

        securityUtil.checkAuthority(warehouse.getBranch());

        return inventoryMapper.toDTOList(
                inventoryRepository.findByWarehouseId(warehouseId));
    }

    @Override
    public List<InventoryDTO> getLowStockByBranch(Long branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Branch not found: " + branchId));

        securityUtil.checkAuthority(branch);

        return inventoryMapper.toDTOList(
                inventoryRepository.findLowStockByBranch(branchId)
        );
    }
    // ═══════════════════════════════════════════════════════════════════
    // Quantity mutators — entity-based, for internal business-logic callers
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public Optional<Inventory> findInventory(
            Long productId,
            Long variantId,
            Long warehouseId) {

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(()-> new InventoryNotFoundException("Warehouse not found: "+ warehouseId));

        Branch branch = warehouse.getBranch();
        securityUtil.checkAuthority(branch);

        Optional<Inventory> inventory = inventoryRepository.findByBranchAndProductAndVariantAndWarehouse(
                branch.getId(),
                productId,
                variantId,
                warehouseId
        );

        inventory.ifPresent(securityUtil::checkAuthority);


        return inventory;
    }

    @Override
    @Transactional
    public Inventory findOrCreateInventory(
            Long productId,
            Long variantId,
            Long warehouseId,
            Long branchId) {

        Objects.requireNonNull(productId, "Product ID is required");
        Objects.requireNonNull(warehouseId, "Warehouse ID is required");
        Objects.requireNonNull(branchId, "Branch ID is required");

        // 1. Load and authorize the branch FIRST.
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Branch not found: " + branchId));

        securityUtil.checkAuthority(branch);

        // 2. Load warehouse.
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Warehouse not found: " + warehouseId));

        // 3. Verify warehouse belongs to the requested branch.
        if (warehouse.getBranch() == null
                || !Objects.equals(
                warehouse.getBranch().getId(),
                branch.getId())) {

            throw new IllegalArgumentException(
                    "Warehouse does not belong to the specified branch");
        }

        validationService.validateWarehouseActive(warehouse);

        // 4. Load product and validate store ownership.
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Product not found: " + productId));

        if(product.getStore() == null
                || branch.getStore() == null
                || !Objects.equals(product.getStore().getId(),
                branch.getStore().getId())){
            throw new InventoryNotFoundException("Product does not belong to the this branch's store");
        }

        validationService.validateProductActive(product);


        // 5. Resolve and validate variant.
        ProductVariant variant = resolveVariant(variantId);

       if(variant != null){
           validationService.validateVariantBelongsToProduct(
                   variant, product);
       }

        // 6. Find inventory using the exact branch/product/variant/warehouse.
        Optional<Inventory> existing =
                inventoryRepository.findByBranchAndProductAndVariantAndWarehouse(
                        branchId,
                        productId,
                        variantId,
                        warehouseId
                );

        if (existing.isPresent()) {
            Inventory inventory = existing.get();

            securityUtil.checkAuthority(inventory);

            validationService.validateInventoryState(inventory);

            return inventory;
        }

        // 7. Create a new zero-stock inventory row.
        Inventory inventory = Inventory.builder()
                .branch(branch)
                .product(product)
                .productVariant(variant)
                .warehouse(warehouse)
                .quantity(0)
                .reservedQuantity(0)
                .reorderLevel(0)
                .lowStockAlert(true)
                .build();

        return inventoryRepository.save(inventory);
    }
    // =========================================================
    // STOCK MOVEMENTS
    // =========================================================

    @Override
    @Transactional
    public Inventory increaseStock(StockMovementCommand command) {

        validateCommand(command);

        Inventory inventory = findByIdForUpdate(command.inventoryId());
        securityUtil.checkAuthority(inventory);

        int previousAvailable = getAvailable(inventory);
        int previousReorderLevel = inventory.getReorderLevel();

        int newQuantity = Math.addExact(
                inventory.getQuantity(),
                command.quantity()
        );

        inventory.setQuantity(newQuantity);
        validationService.validateInventoryState(inventory);



        Inventory saved = inventoryRepository.save(inventory);

        recordTransaction(saved, command, command.quantity());

        publishEvents(
                saved,
                previousAvailable,
                previousReorderLevel,
                getAvailable(saved),
                saved.getReorderLevel()
        );

        return saved;
    }

    @Override
    @Transactional
    public Inventory decreaseStock(StockMovementCommand command) {

        validateCommand(command);

        Inventory inventory = findByIdForUpdate(command.inventoryId());
        securityUtil.checkAuthority(inventory);


        int previousAvailable = getAvailable(inventory);
        int previousReorderLevel = inventory.getReorderLevel();

        validationService.validateSufficientStock(
                previousAvailable,
                command.quantity()
        );


        inventory.setQuantity(
                Math.subtractExact(inventory.getQuantity(),command.quantity())
        );

        validationService.validateInventoryState(inventory);

        Inventory saved = inventoryRepository.save(inventory);

        recordTransaction(saved, command, -command.quantity());

        publishEvents(
                saved,
                previousAvailable,
                previousReorderLevel,
                getAvailable(saved),
                saved.getReorderLevel()
        );

        return saved;
    }

    @Override
    @Transactional
    public Inventory reserveStock(Long inventoryId, int quantity) {

        validationService.validatePositiveQuantity(quantity);

        Inventory inventory = findByIdForUpdate(inventoryId);
        securityUtil.checkAuthority(inventory);


        int previousAvailable = getAvailable(inventory);
        int previousReorderLevel = inventory.getReorderLevel();

        validationService.validateReservationWithinAvailable(
                previousAvailable,
                quantity
        );

        inventory.setReservedQuantity(
                Math.addExact(inventory.getReservedQuantity(), quantity)
        );
        validationService.validateInventoryState(inventory);

        Inventory saved = inventoryRepository.save(inventory);

        publishEvents(
                saved,
                previousAvailable,
                previousReorderLevel,
                getAvailable(saved),
                saved.getReorderLevel()
        );

        return saved;
    }

    @Override
    @Transactional
    public Inventory releaseReservedStock(Long inventoryId, int quantity) {

        validationService.validatePositiveQuantity(quantity);

        Inventory inventory = findByIdForUpdate(inventoryId);
        securityUtil.checkAuthority(inventory);


        int previousAvailable = getAvailable(inventory);
        int previousReorderLevel = inventory.getReorderLevel();

        validationService.validateReservationRelease(
                inventory.getReservedQuantity(),
                quantity
        );

        inventory.setReservedQuantity(
               Math.subtractExact(inventory.getReservedQuantity(), quantity)
        );
        validationService.validateInventoryState(inventory);

        Inventory saved = inventoryRepository.save(inventory);

        publishEvents(
                saved,
                previousAvailable,
                previousReorderLevel,
                getAvailable(saved),
                saved.getReorderLevel()
        );

        return saved;
    }

    @Override
    @Transactional
    public Inventory fulfillReservedStock(StockMovementCommand command) {

        validateCommand(command);

        Inventory inventory = findByIdForUpdate(command.inventoryId());
        securityUtil.checkAuthority(inventory);


        int previousAvailable = getAvailable(inventory);
        int previousReorderLevel = inventory.getReorderLevel();

        validationService.validateReservationRelease(
                inventory.getReservedQuantity(),
                command.quantity()
        );

        // Fulfillment consumes both physical stock and its reservation.
        inventory.setQuantity(
                Math.subtractExact(inventory.getQuantity(), command.quantity())
        );

        inventory.setReservedQuantity(
                Math.subtractExact( inventory.getReservedQuantity(), command.quantity())
        );

        validationService.validateInventoryState(inventory);

        Inventory saved = inventoryRepository.save(inventory);

        recordTransaction(saved, command, -command.quantity());

        publishEvents(
                saved,
                previousAvailable,
                previousReorderLevel,
                getAvailable(saved),
                saved.getReorderLevel()
        );

        return saved;
    }

    @Override
    public int getAvailableQuantity(Long inventoryId) {
        Inventory inventory = findByIdOrThrow(inventoryId);
        securityUtil.checkAuthority(inventory);

        return getAvailable(inventory);
    }

    // =========================================================
    // PRIVATE HELPERS
    // =========================================================

    private Inventory findByIdOrThrow(Long inventoryId) {
        return inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found: " + inventoryId));
    }

    private Inventory findByIdForUpdate(Long inventoryId) {
        Objects.requireNonNull(inventoryId, "Inventory ID is required");
        List<Long> branchIds =
                branchAuthorization.getAuthorizedBranchIds();

        if (branchIds.isEmpty()) {
            throw new InventoryNotFoundException(
                    "Inventory not found: " + inventoryId
            );
        }
        return inventoryRepository
                .findByIdAndAuthorizedBranchesForUpdate(inventoryId, branchIds)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found: " + inventoryId
                ));
    }

    private ProductVariant resolveVariant(Long variantId) {
        if (variantId == null) {
            return null;
        }

        return productVariantRepository.findById(variantId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Product variant not found: " + variantId));
    }

    private int getAvailable(Inventory inventory) {
        validationService.validateInventoryState(inventory);
        return calculationService.getAvailableQuantity(
                inventory.getQuantity(),
                inventory.getReservedQuantity()
        );
    }

    private void validateCommand(StockMovementCommand command) {
        Objects.requireNonNull(command, "Stock movement command is required");

        validationService.validatePositiveQuantity(command.quantity());

        if (command.movementType() == null) {
            throw new IllegalArgumentException("Movement type is required");
        }
    }

    private void validateNonNegative(Integer value, String fieldName) {
        if (value != null && value < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be negative");
        }
    }

    private void recordTransaction(
            Inventory inventory,
            StockMovementCommand command,
            int signedQuantity) {

        movementTypeValidationService.validateQuantityDirection(
                signedQuantity,
                command.movementType()
        );

        inventoryTransactionService.recordTransaction(
                inventory,
                signedQuantity,
                command.movementType(),
                command.unitCost(),
                command.referenceType(),
                command.referenceId(),
                command.referenceLineId(),
                securityUtil.getCurrentUser(),
                command.note()
        );

    }

    private void publishEvents(
            Inventory inventory,
            int previousAvailable,
            int previousReorderLevel,
            int currentAvailable,
            int currentReorderLevel) {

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
