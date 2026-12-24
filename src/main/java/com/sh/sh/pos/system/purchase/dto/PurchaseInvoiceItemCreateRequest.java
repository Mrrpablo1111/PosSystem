
package com.sh.sh.pos.system.purchase.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseInvoiceItemCreateRequest {

    @NotNull(message = "Purchase order item ID is required")
    @Positive
    private Long purchaseOrderItemId;

    @NotNull(message = "Goods receipt item ID is required")
    @Positive
    private Long goodsReceiptItemId;

    @NotNull(message = "Invoice quantity is required")
    @Positive
    @Min(value = 1, message = "Invoice quantity must be at least 1")
    private Integer quantity;
}
