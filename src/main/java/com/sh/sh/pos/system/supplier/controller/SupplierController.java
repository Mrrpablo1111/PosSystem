package com.sh.sh.pos.system.supplier.controller;

import java.util.List;

import com.sh.sh.pos.system.supplier.dto.request.SupplierCreateRequest;
import com.sh.sh.pos.system.supplier.dto.request.SupplierUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sh.sh.pos.system.supplier.dto.SupplierDTO;
import com.sh.sh.pos.system.supplier.service.SupplierService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    public ResponseEntity<SupplierDTO> create(
            @Valid @RequestBody SupplierCreateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(supplierService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupplierDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody SupplierUpdateRequest request) {

        return ResponseEntity.ok(supplierService.update(id, request));
    }
    @GetMapping("/{id}")
    public SupplierDTO getById(@PathVariable Long id) {
        return supplierService.getById(id);
    }

    @GetMapping("/store/{storeId}")
    public List<SupplierDTO> getByStore(@PathVariable Long storeId) {
        return supplierService.getByStore(storeId);
    }

    @PutMapping("/{id}/inactive")
    public void inactive(@PathVariable Long id) {
        supplierService.inactive(id);
    }

    @PutMapping("/{id}/activate")
    public void activate(@PathVariable Long id) {
        supplierService.activate(id);
    }
}