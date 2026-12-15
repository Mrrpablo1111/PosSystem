package com.sh.sh.pos.system.inventory.controller;

import java.util.List;

import com.sh.sh.pos.system.inventory.dto.request.InventoryCreateRequest;
import com.sh.sh.pos.system.inventory.dto.request.InventoryUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sh.sh.pos.system.inventory.dto.response.InventoryDTO;
import com.sh.sh.pos.system.inventory.service.InventoryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventories")
public class InventoryController {

    private final InventoryService inventoryService;

    // ═══════════════════════════════════════════════════════════════════
    // Existing endpoints — unchanged
    // ═══════════════════════════════════════════════════════════════════

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<InventoryDTO> createInventory(@Valid  @RequestBody InventoryCreateRequest request) {
        InventoryDTO response = inventoryService.createInventory(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{inventoryId}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<InventoryDTO> updateInventory(@PathVariable Long inventoryId,
                                                        @Valid @RequestBody InventoryUpdateRequest request) {
        InventoryDTO response = inventoryService.updateInventory(inventoryId, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{inventoryId}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<InventoryDTO> getInventoryById(
            @PathVariable Long inventoryId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryById(inventoryId)
        );
    }

    /**
     * Now returns a list — one product can sit in several warehouses
     */
    @GetMapping("/product/{productId}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<List<InventoryDTO>> getInventoryByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getInventoryByProductId(productId)
        );
    }

    @GetMapping("/branch/{branchId}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<List<InventoryDTO>> getInventoryByBranch(
            @PathVariable Long branchId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByBranch(branchId)
        );
    }

    @GetMapping("/warehouse/{warehouseId}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<List<InventoryDTO>> getInventoryByWarehouse(
            @PathVariable Long warehouseId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByWarehouse(warehouseId)
        );
    }

    @GetMapping("/branch/{branchId}/low-stock")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<List<InventoryDTO>> getLowStockByBranch(
            @PathVariable Long branchId) {

        return ResponseEntity.ok(
                inventoryService.getLowStockByBranch(branchId)
        );
    }


    @GetMapping("/{inventoryId}/available")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER', 'ROLE_BRANCH_MANAGER')")
    public ResponseEntity<Integer> getAvailableQuantity(
            @PathVariable Long inventoryId) {

        return ResponseEntity.ok(
                inventoryService.getAvailableQuantity(inventoryId)
        );
    }

}
