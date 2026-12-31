package com.sh.sh.pos.system.inventory.adjustment.controller;

import com.sh.sh.pos.system.inventory.adjustment.dto.request.*;
import com.sh.sh.pos.system.inventory.adjustment.dto.response.InventoryAdjustmentResponse;
import com.sh.sh.pos.system.inventory.adjustment.service.InventoryAdjustmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory-adjustments")
@RequiredArgsConstructor
public class InventoryAdjustmentController {

    private final InventoryAdjustmentService adjustmentService;

    @PostMapping
    public ResponseEntity<InventoryAdjustmentResponse> createAdjustment(
            @Valid @RequestBody CreateInventoryAdjustmentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adjustmentService.createAdjustment(request));
    }

    @PostMapping("/{adjustmentId}/lines")
    public ResponseEntity<InventoryAdjustmentResponse> addLine(
            @PathVariable Long adjustmentId,
            @Valid @RequestBody AddInventoryAdjustmentLineRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adjustmentService.addLine(adjustmentId, request));
    }

    @PutMapping("/{adjustmentId}/lines/{lineId}")
    public ResponseEntity<InventoryAdjustmentResponse> updateLine(
            @PathVariable Long adjustmentId,
            @PathVariable Long lineId,
            @Valid @RequestBody UpdateInventoryAdjustmentLineRequest request) {

        return ResponseEntity.ok(
                adjustmentService.updateLine(adjustmentId, lineId, request)
        );
    }

    @DeleteMapping("/{adjustmentId}/lines/{lineId}")
    public ResponseEntity<InventoryAdjustmentResponse> removeLine(
            @PathVariable Long adjustmentId,
            @PathVariable Long lineId) {

        return ResponseEntity.ok(
                adjustmentService.removeLine(adjustmentId, lineId)
        );
    }

    @PostMapping("/{adjustmentId}/submit")
    public ResponseEntity<InventoryAdjustmentResponse> submitAdjustment(
            @PathVariable Long adjustmentId) {

        return ResponseEntity.ok(
                adjustmentService.submitAdjustment(adjustmentId)
        );
    }

    @PostMapping("/{adjustmentId}/approve")
    public ResponseEntity<InventoryAdjustmentResponse> approveAdjustment(
            @PathVariable Long adjustmentId) {

        return ResponseEntity.ok(
                adjustmentService.approveAdjustment(adjustmentId)
        );
    }

    @PostMapping("/{adjustmentId}/reject")
    public ResponseEntity<InventoryAdjustmentResponse> rejectAdjustment(
            @PathVariable Long adjustmentId,
            @Valid @RequestBody RejectInventoryAdjustmentRequest request) {

        return ResponseEntity.ok(
                adjustmentService.rejectAdjustment(adjustmentId, request)
        );
    }

    @PostMapping("/{adjustmentId}/post")
    public ResponseEntity<InventoryAdjustmentResponse> postAdjustment(
            @PathVariable Long adjustmentId) {

        return ResponseEntity.ok(
                adjustmentService.postAdjustment(adjustmentId)
        );
    }

    @PostMapping("/{adjustmentId}/cancel")
    public ResponseEntity<InventoryAdjustmentResponse> cancelAdjustment(
            @PathVariable Long adjustmentId) {

        return ResponseEntity.ok(
                adjustmentService.cancelAdjustment(adjustmentId)
        );
    }

    @GetMapping("/{adjustmentId}")
    public ResponseEntity<InventoryAdjustmentResponse> getAdjustmentById(
            @PathVariable Long adjustmentId) {

        return ResponseEntity.ok(
                adjustmentService.getAdjustmentById(adjustmentId)
        );
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<InventoryAdjustmentResponse>> getAdjustmentsByBranch(
            @PathVariable Long branchId) {

        return ResponseEntity.ok(
                adjustmentService.getAdjustmentsByBranch(branchId)
        );
    }
}