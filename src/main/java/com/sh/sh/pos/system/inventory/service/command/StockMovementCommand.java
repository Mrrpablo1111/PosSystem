
package com.sh.sh.pos.system.inventory.service.command;

import java.math.BigDecimal;

import com.sh.sh.pos.system.domain.MovementType;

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
            throw new IllegalArgumentException(
                    "Inventory ID must be greater than zero"
            );
        }

        // Always use a positive quantity magnitude.
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (movementType == null) {
            throw new IllegalArgumentException(
                    "Movement type is required"
            );
        }

        if (referenceType == null || referenceType.isBlank()) {
            throw new IllegalArgumentException(
                    "Reference type is required"
            );
        }

        if (referenceId == null || referenceId <= 0) {
            throw new IllegalArgumentException(
                    "Reference ID must be greater than zero"
            );
        }

        if (referenceLineId != null && referenceLineId <= 0) {
            throw new IllegalArgumentException(
                    "Reference line ID must be greater than zero"
            );
        }

        if (unitCost != null && unitCost.signum() < 0) {
            throw new IllegalArgumentException(
                    "Unit cost cannot be negative"
            );
        }

        if (note != null && note.length() > 500) {
            throw new IllegalArgumentException(
                    "Note cannot exceed 500 characters"
            );
        }
    }
}
