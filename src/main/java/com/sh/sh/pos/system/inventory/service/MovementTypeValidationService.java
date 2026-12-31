
package com.sh.sh.pos.system.inventory.service;

import org.springframework.stereotype.Component;

import com.sh.sh.pos.system.domain.MovementType;
import com.sh.sh.pos.system.exception.inventoryexception.InventoryValidationException;

@Component
public class MovementTypeValidationService {

    public void validateQuantityDirection(
            int quantityDelta,
            MovementType movementType
    ) {
        if (movementType == null) {
            throw new InventoryValidationException(
                    "Movement type is required"
            );
        }

        if (quantityDelta == 0) {
            throw new InventoryValidationException(
                    "Transaction quantity cannot be zero"
            );
        }

        switch (movementType) {

            // Stock-in movements
            case PURCHASE,
                 RETURN,
                 TRANSFER_IN,
                 RECEIPT,
                 SALES_RETURN,
                 OPENING_STOCK -> validatePositive(
                    quantityDelta,
                    movementType
            );

            // Stock-out movements
            case SALE,
                 DAMAGE,
                 TRANSFER_OUT,
                 PURCHASE_RETURN -> validateNegative(
                    quantityDelta,
                    movementType
            );

            // Manual correction can increase or decrease stock
            case ADJUSTMENT -> {
                validateAdjustment(quantityDelta);
                // Both positive and negative quantities are allowed.
            }
        }
    }

    private void validateAdjustment(int quantityDelta){
        if(quantityDelta == 0){
            throw new InventoryValidationException(
                    "Adjustment quantity cannot be zero"
            );
        }
    }

    private void validatePositive(
            int quantityDelta,
            MovementType movementType
    ) {
        if (quantityDelta < 0) {
            throw new InventoryValidationException(
                    movementType + " must have a positive quantity"
            );
        }
    }

    private void validateNegative(
            int quantityDelta,
            MovementType movementType
    ) {
        if (quantityDelta > 0) {
            throw new InventoryValidationException(
                    movementType + " must have a negative quantity"
            );
        }
    }
}
