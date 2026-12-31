
package com.sh.sh.pos.system.inventory.controller;


import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sh.sh.pos.system.common.response.ApiResponse;
import com.sh.sh.pos.system.inventory.dto.response.InventoryTransactionDTO;
import com.sh.sh.pos.system.inventory.service.InventoryTransactionService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventory-transactions")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAuthority('INVENTORY_VIEW')")
public class InventoryTransactionController {

    private final InventoryTransactionService transactionService;

    // =========================================================
    // GET ALL / FILTERED TRANSACTION HISTORY
    // =========================================================

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAll(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page cannot be negative")
            int page,

            @RequestParam(defaultValue = "50")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size cannot exceed 100")
            int size,

            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long warehouseId) {

        // Both filters
        if (productId != null && warehouseId != null) {
            List<InventoryTransactionDTO> data =
                    transactionService.getByProductAndWarehouse(
                            productId,
                            warehouseId
                    );

            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Inventory transactions fetched",
                            data
                    )
            );
        }

        // Product filter
        if (productId != null) {
            List<InventoryTransactionDTO> data =
                    transactionService.getByProduct(productId);

            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Inventory transactions fetched",
                            data
                    )
            );
        }

        // Warehouse filter
        if (warehouseId != null) {
            List<InventoryTransactionDTO> data =
                    transactionService.getByWarehouse(warehouseId);

            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Inventory transactions fetched",
                            data
                    )
            );
        }

        // Default paginated history
        Page<InventoryTransactionDTO> data =
                transactionService.getAll(page, size);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory transactions fetched",
                        data
                )
        );
    }

    // =========================================================
    // GET TRANSACTION BY ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryTransactionDTO>> getById(
            @PathVariable Long id)  {

        InventoryTransactionDTO data =
                transactionService.getById(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory transaction fetched",
                        data
                )
        );
    }

    // =========================================================
    // GET TRANSACTIONS BY DOCUMENT REFERENCE
    // Example: /reference/GOODS_RECEIPT/42
    // =========================================================

    @GetMapping("/reference/{referenceType}/{referenceId}")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDTO>>> getByReference(
            @PathVariable String referenceType,
            @PathVariable Long referenceId)
           {

        List<InventoryTransactionDTO> data =
                transactionService.getByReference(
                        referenceType,
                        referenceId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory transactions fetched",
                        data
                )
        );
    }

    // =========================================================
    // GET TRANSACTIONS BY DATE RANGE
    // =========================================================

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDTO>>> getByDateRange(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to){

        List<InventoryTransactionDTO> data =
                transactionService.getByDateRange(from, to);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory transactions fetched",
                        data
                )
        );
    }

    // =========================================================
    // GET LEDGER NET QUANTITY
    // =========================================================

    @GetMapping("/net-quantity")
    public ResponseEntity<ApiResponse<Long>> getNetQuantity(
            @RequestParam Long productId,

            @RequestParam(required = false)
            Long variantId,

            @RequestParam Long warehouseId)
           {

        Long quantity = transactionService.getNetQuantity(
                productId,
                variantId,
                warehouseId
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Net quantity computed",
                        quantity
                )
        );
    }
}
