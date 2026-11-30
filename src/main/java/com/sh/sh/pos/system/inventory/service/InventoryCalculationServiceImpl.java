package com.sh.sh.pos.system.inventory.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.sh.sh.pos.system.domain.StockStatus;
import org.springframework.stereotype.Service;

@Service
public class InventoryCalculationServiceImpl implements InventoryCalculationService {

    private static final int MONEY_SCALE =2;
    private static final int CALCULATION_SCALE =2;

    @Override
    public int getAvailableQuantity(int onHandQuantity, int reservedQuantity) {
        if(onHandQuantity < 0 || reservedQuantity < 0){
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        if(reservedQuantity > onHandQuantity){
            throw new IllegalStateException("Reserved quantity cannot be greater than on-hand quantity");
        }
        return onHandQuantity - reservedQuantity;
    }


    @Override
    public BigDecimal getInventoryValue(int quantity, BigDecimal unitCost) {
        if (quantity <0 ){
            throw new IllegalArgumentException("Inventory quantity cannot be negative");
        }
        if(unitCost == null || unitCost.signum() < 0){
            throw new IllegalArgumentException("Unit cost must be provided and cannot be negative");
        }
        return unitCost.multiply(BigDecimal.valueOf(quantity)).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getProfit(BigDecimal sellingPrice, BigDecimal costPrice) {
       validatePrices(sellingPrice, costPrice);

        return sellingPrice.subtract(costPrice).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getMargin(BigDecimal sellingPrice, BigDecimal costPrice) {

        validatePrices(sellingPrice, costPrice);
        if (sellingPrice.signum() == 0) {
            throw new IllegalArgumentException("Selling price must be greater than zero to calculate margin");
        }
        BigDecimal profit = sellingPrice.subtract(costPrice);
        return profit
                .divide(sellingPrice, CALCULATION_SCALE, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public boolean isLowStock(int availableQuantity, int reorderLevel) {
        validateStockLevels(availableQuantity, reorderLevel);
        return availableQuantity <= reorderLevel;
    }

    @Override
    public boolean isOutOfStock(int availableQuantity) {
        if (availableQuantity < 0) {
            throw new IllegalArgumentException(
                    "Available quantity cannot be negative"
            );
        }

        return availableQuantity == 0;
    }

    @Override
    public StockStatus getStockStatus(int availableQuantity, int reorderLevel) {
        if (isOutOfStock(availableQuantity)){
            return StockStatus.OUT;
        }
        if (isLowStock(availableQuantity, reorderLevel)){
            return StockStatus.LOW;
        }
        return StockStatus.OK;
    }

    // validate
    private void validatePrices(BigDecimal sellingPrice, BigDecimal costPrice){
        if(sellingPrice == null || costPrice == null){
            throw new IllegalArgumentException("Selling price and cost price are required");
        }
        if(sellingPrice.signum() < 0 || costPrice.signum() < 0){
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    private void validateStockLevels(
            int availableQuantity, int reorderLevel
    ){
        if(availableQuantity < 0 || reorderLevel <0){
            throw new IllegalArgumentException("Stock levels cannot be negative");
        }
    }

}
