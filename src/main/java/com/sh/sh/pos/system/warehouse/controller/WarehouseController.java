package com.sh.sh.pos.system.warehouse.controller;


import com.sh.sh.pos.system.warehouse.dto.request.WarehouseCreateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sh.sh.pos.system.warehouse.dto.response.WarehouseDTO;
import com.sh.sh.pos.system.warehouse.service.WarehouseService;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    public ResponseEntity<WarehouseDTO> create(
            @Valid @RequestBody WarehouseCreateRequest request) {

        WarehouseDTO created = warehouseService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<WarehouseDTO> update(
            @PathVariable Long id,
            @RequestBody WarehouseDTO dto
    ) {
        return ResponseEntity.ok(
                warehouseService.update(id, dto)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseDTO> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                warehouseService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<WarehouseDTO>> getAll() {
        return ResponseEntity.ok(
                warehouseService.getAll()
        );
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<WarehouseDTO>> getByBranch(
            @PathVariable Long branchId
    ) {
        return ResponseEntity.ok(
                warehouseService.getByBranch(branchId)
        );
    }

    @GetMapping("/branch/{branchId}/default")
    public ResponseEntity<WarehouseDTO> getDefaultWarehouse(
            @PathVariable Long branchId
    ) {
        return ResponseEntity.ok(
                warehouseService.getDefaultWarehouse(branchId)
        );
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivate(
            @PathVariable Long id
    ) {
        warehouseService.deactivate(id);
        return ResponseEntity.ok("Warehouse deactivated successfully");
    }
}