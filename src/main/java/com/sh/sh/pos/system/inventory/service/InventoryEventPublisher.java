
package com.sh.sh.pos.system.inventory.service;

import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.inventory.service.event.InventoryLowStockEvent;
import com.sh.sh.pos.system.inventory.service.event.InventoryUpdatedEvent;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public void publishStockUpdated(
            Inventory inventory,
            int previousAvailable,
            int currentAvailable
    ) {
        eventPublisher.publishEvent(new InventoryUpdatedEvent(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getWarehouse().getId(),
                inventory.getBranch().getId(),
                inventory.getQuantity(),
                inventory.getReservedQuantity(),
                currentAvailable
        ));

        int reorderLevel = inventory.getReorderLevel();

        boolean crossedIntoLowStock =
                previousAvailable > reorderLevel
                        && currentAvailable <= reorderLevel;

        if (crossedIntoLowStock) {
            eventPublisher.publishEvent(new InventoryLowStockEvent(
                    inventory.getId(),
                    inventory.getProduct().getId(),
                    inventory.getWarehouse().getId(),
                    inventory.getBranch().getId(),
                    previousAvailable,
                    currentAvailable,
                    reorderLevel
            ));
        }
    }
}
