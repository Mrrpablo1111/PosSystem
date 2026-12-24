
package com.sh.sh.pos.system.purchase.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceCreateRequest;
import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceDTO;
import com.sh.sh.pos.system.purchase.service.PurchaseInvoiceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/purchase-invoices")
@RequiredArgsConstructor
@Validated
public class PurchaseInvoiceController {

    private final PurchaseInvoiceService purchaseInvoiceService;

    /**
     * Create a purchase invoice from a purchase order
     * and completed goods receipt items.
     */
    @PostMapping
    public ResponseEntity<PurchaseInvoiceDTO> create(
            @Valid @RequestBody PurchaseInvoiceCreateRequest request) {

        PurchaseInvoiceDTO invoice =
                purchaseInvoiceService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(invoice);
    }

    /**
     * Get one invoice belonging to the current store.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PurchaseInvoiceDTO> getById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                purchaseInvoiceService.getById(id)
        );
    }

    /**
     * Get all invoices belonging to the current store.
     */
    @GetMapping
    public ResponseEntity<List<PurchaseInvoiceDTO>> getAll() {

        return ResponseEntity.ok(
                purchaseInvoiceService.getAll()
        );
    }

    /**
     * Approve a draft invoice.
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<PurchaseInvoiceDTO> approve(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                purchaseInvoiceService.approve(id)
        );
    }

    /**
     * Post an approved invoice.
     */
    @PostMapping("/{id}/post")
    public ResponseEntity<PurchaseInvoiceDTO> post(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                purchaseInvoiceService.post(id)
        );
    }

    /**
     * Cancel an invoice that has not been posted.
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<PurchaseInvoiceDTO> cancel(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                purchaseInvoiceService.cancel(id)
        );
    }

    @GetMapping("/purchase-order/{purchaseOrderId}")
    public ResponseEntity<List<PurchaseInvoiceDTO>> getByPurchaseOrderId(
            @PathVariable @Positive Long purchaseOrderId
    ) {
        return ResponseEntity.ok(
                purchaseInvoiceService.getByPurchaseOrderId(purchaseOrderId)
        );
    }
}
