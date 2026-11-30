package com.sh.sh.pos.system.supplier.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sh.sh.pos.system.supplier.dto.SupplierLedgerDTO;
import com.sh.sh.pos.system.supplier.service.SupplierLedgerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierLedgerController {

    private final SupplierLedgerService supplierLedgerService;

    @GetMapping("/{supplierId}/ledger")
    public ResponseEntity<SupplierLedgerDTO> getLedger(
            @PathVariable Long supplierId) {

        return ResponseEntity.ok(
                supplierLedgerService.getLedger(supplierId));
    }
}