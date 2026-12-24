package com.sh.sh.pos.system.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseInvoiceCreateRequest {
    @NotNull(message = "Purchase order ID is required")
    private Long purchaseOrderId;

    /**
     * Supplier's invoice/reference number.
     * This is different from our system-generated invoiceNumber.
     */
    @NotBlank(message = "Supplier invoice number is required")
    @Size(max = 100, message = "Supplier invoice number cannot exceed 100 characters")
    private String supplierInvoiceNo;

    @NotNull(message = "Invoice date is required")
    private LocalDate invoiceDate;

    /**
     * Optional payment due date.
     */
    private LocalDate dueDate;

    @NotNull(message = "Discount is required")
    @DecimalMin(value = "0.00", message = "Discount cannot be negative")
    private BigDecimal discount;

    @NotNull(message = "Tax is required")
    @DecimalMin(value = "0.00", message = "Tax cannot be negative")
    private BigDecimal tax;

    @NotNull(message = "Shipping cost is required")
    @DecimalMin(value = "0.00", message = "Shipping cost cannot be negative")
    private BigDecimal shippingCost;

    @Size(max = 1000, message = "Note cannot exceed 1000 characters")
    private String note;

    @NotEmpty(message = "Invoice must contain at least one item")
    @Valid
    private List<PurchaseInvoiceItemCreateRequest> items;
}
