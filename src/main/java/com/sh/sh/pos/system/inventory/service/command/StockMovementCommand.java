package com.sh.sh.pos.system.inventory.service.command;

import com.sh.sh.pos.system.domain.MovementType;

import java.math.BigDecimal;

public record StockMovementCommand(
        Long inventoryId,
        int quantity,
        MovementType movementType,
        String referenceType,
        Long referenceId,
        Long referenceLineId,
        BigDecimal unitCost,
        String note
) {
    public StockMovementCommand {
        if (inventoryId == null || inventoryId <= 0) {
            throw new IllegalArgumentException("Inventory ID is required");
        }

        if (quantity == 0) {
            throw new IllegalArgumentException("Quantity cannot be zero");
        }

        if (movementType == null) {
            throw new IllegalArgumentException("Movement type is required");
        }

        if (referenceType == null || referenceType.isBlank()) {
            throw new IllegalArgumentException("Reference type is required");
        }

        if (referenceId == null || referenceId <= 0) {
            throw new IllegalArgumentException("Reference ID is required");
        }

        if (unitCost != null && unitCost.signum() < 0) {
            throw new IllegalArgumentException("Unit cost cannot be negative");
        }
    }
}
