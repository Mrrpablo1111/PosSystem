
package com.sh.sh.pos.system.inventory.service;

import java.util.Objects;

import org.springframework.stereotype.Service;

import com.sh.sh.pos.system.exception.inventoryexception.InsufficientStockException;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryNotFoundException;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryValidationException;
import com.sh.sh.pos.system.exception.inventoryexception.WarehouseNotFoundException;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.warehouse.model.Warehouse;

@Service
public class InventoryValidationServiceImpl
        implements InventoryValidationService {

    @Override
    public void validateInventoryExists(Inventory inventory) {
        if (inventory == null) {
            throw new InventoryNotFoundException("Inventory not found");
        }
    }

    @Override
    public void validateWarehouseActive(Warehouse warehouse) {
        if (warehouse == null) {
            throw new WarehouseNotFoundException("Warehouse not found");
        }

        if (Boolean.FALSE.equals(warehouse.getActive())) {
            throw new InventoryValidationException(
                    "Cannot perform inventory operations for an inactive warehouse"
            );
        }
    }

    @Override
    public void validateProductActive(Product product) {
        if (product == null) {
            throw new InventoryValidationException("Product not found");
        }

        if (Boolean.FALSE.equals(product.getActive())) {
            throw new InventoryValidationException(
                    "Cannot perform inventory operations for an inactive product: "
                            + product.getName()
            );
        }
    }

    @Override
    public void validateInventoryState(Inventory inventory) {
        validateInventoryExists(inventory);

        if (inventory.getQuantity() == null
                || inventory.getQuantity() < 0) {
            throw new InventoryValidationException(
                    "Inventory quantity cannot be negative"
            );
        }

        if (inventory.getReservedQuantity() == null
                || inventory.getReservedQuantity() < 0) {
            throw new InventoryValidationException(
                    "Reserved quantity cannot be negative"
            );
        }

        if (inventory.getReservedQuantity() > inventory.getQuantity()) {
            throw new InventoryValidationException(
                    "Reserved quantity cannot exceed physical quantity"
            );
        }

        if (inventory.getReorderLevel() == null
                || inventory.getReorderLevel() < 0) {
            throw new InventoryValidationException(
                    "Reorder level cannot be negative"
            );
        }
    }

    @Override
    public void validateVariantBelongsToProduct(
            ProductVariant variant,
            Product product) {

        if (product == null) {
            throw new InventoryValidationException("Product is required");
        }

        if (variant == null) {
            return;
        }

        if (variant.getProduct() == null
                || !Objects.equals(
                variant.getProduct().getId(),
                product.getId())) {

            throw new InventoryValidationException(
                    "Variant " + variant.getId()
                            + " does not belong to product " + product.getId()
            );
        }
    }

    @Override
    public void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InventoryValidationException(
                    "Quantity must be greater than zero"
            );
        }
    }

    @Override
    public void validateSufficientStock(
            int availableQuantity,
            int requestedQuantity) {

        validatePositiveQuantity(requestedQuantity);

        if (availableQuantity < 0) {
            throw new InventoryValidationException(
                    "Available quantity cannot be negative"
            );
        }

        if (requestedQuantity > availableQuantity) {
            throw new InsufficientStockException(
                    "Insufficient stock. Available: "
                            + availableQuantity
                            + ", requested: "
                            + requestedQuantity
            );
        }
    }

    @Override
    public void validateReservationWithinAvailable(
            int availableQuantity,
            int requestedReserve) {

        validateSufficientStock(availableQuantity, requestedReserve);
    }

    @Override
    public void validateReservationRelease(
            int reservedQuantity,
            int requestedRelease) {

        validatePositiveQuantity(requestedRelease);

        if (reservedQuantity < 0) {
            throw new InventoryValidationException(
                    "Reserved quantity cannot be negative"
            );
        }

        if (requestedRelease > reservedQuantity) {
            throw new InventoryValidationException(
                    "Cannot release more than the reserved quantity. "
                            + "Reserved: " + reservedQuantity
                            + ", requested: " + requestedRelease
            );
        }
    }
}
