package com.sh.sh.pos.system.inventory.service;

import com.sh.sh.pos.system.domain.StockStatus;

import java.math.BigDecimal;

public interface InventoryCalculationService {

    /** available = onHand - reserved (never returns negative — clamps at 0) */
    int getAvailableQuantity(int onHandQuantity, int reservedQuantity);



    BigDecimal getInventoryValue(int quantity, BigDecimal unitCost);

    BigDecimal getProfit(BigDecimal sellingPrice, BigDecimal costPrice);

    /** Returns a percentage, e.g. 33.33 for a $12 sell / $8 cost item. Returns
     *  BigDecimal.ZERO if sellingPrice is zero or null (never divides by zero). */
    BigDecimal getMargin(BigDecimal sellingPrice, BigDecimal costPrice);

    boolean isLowStock(int availableQuantity, int reorderLevel);

    boolean isOutOfStock(int availableQuantity);

    /** "OUT_OF_STOCK" | "LOW" | "OK" — single source of truth for stock-status
     *  badges across dashboard, reports, and product detail pages. */
    StockStatus getStockStatus(int availableQuantity, int reorderLevel);
}
