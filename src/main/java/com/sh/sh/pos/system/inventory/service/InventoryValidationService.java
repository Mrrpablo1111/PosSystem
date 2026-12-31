package com.sh.sh.pos.system.inventory.service;

import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
// ADAPT: import your real ProductVariant entity package
import com.sh.sh.pos.system.product.model.ProductVariant;


public interface InventoryValidationService {

    void validateInventoryExists(Inventory inventory);
    void validateWarehouseActive(Warehouse warehouse);
    void validateProductActive(Product product);
    void validateInventoryState(Inventory inventory);

    void validateVariantBelongsToProduct(
            ProductVariant variant,
            Product product
    );

    void validatePositiveQuantity(int quantity);

    void validateSufficientStock(
            int availableQuantity,
            int requestedQuantity
    );

    void validateReservationWithinAvailable(
            int availableQuantity,
            int requestedReserve
    );

    void validateReservationRelease(
            int reservedQuantity,
            int requestedRelease
    );
}
