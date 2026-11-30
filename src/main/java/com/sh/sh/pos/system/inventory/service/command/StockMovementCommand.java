package com.sh.sh.pos.system.inventory.service.command;

import com.sh.sh.pos.system.domain.MovementType;

import java.math.BigDecimal;

public record StockMovementCommand(
        Long inventoryId,
        int quantity,
        MovementType movementType,
        String referenceType,
        Long referenceId,
        BigDecimal unitCost,
        String note
) {
    public StockMovementCommand {
        if (inventoryId == null) {
            throw new IllegalArgumentException("Inventory ID is required");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        if (movementType == null) {
            throw new IllegalArgumentException("Movement type is required");
        }

        if (unitCost != null && unitCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit cost cannot be negative");
        }
    }
}