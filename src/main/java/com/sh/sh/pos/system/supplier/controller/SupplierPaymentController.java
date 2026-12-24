
package com.sh.sh.pos.system.supplier.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sh.sh.pos.system.supplier.dto.SupplierPaymentDTO;
import com.sh.sh.pos.system.supplier.dto.request.CreateSupplierPaymentRequest;
import com.sh.sh.pos.system.supplier.service.SupplierPaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/supplier-payments")
@RequiredArgsConstructor
public class SupplierPaymentController {

    private final SupplierPaymentService supplierPaymentService;

    @PostMapping
    public ResponseEntity<SupplierPaymentDTO> create(
            @Valid @RequestBody CreateSupplierPaymentRequest request
    ) {

        SupplierPaymentDTO response =
                supplierPaymentService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
