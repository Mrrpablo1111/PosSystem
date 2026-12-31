package com.sh.sh.pos.system.inventory.adjustment.service;

import com.sh.sh.pos.system.inventory.adjustment.dto.request.*;
import com.sh.sh.pos.system.inventory.adjustment.dto.response.InventoryAdjustmentResponse;

import java.util.List;

public interface InventoryAdjustmentService {

    InventoryAdjustmentResponse createAdjustment(
            CreateInventoryAdjustmentRequest request
    );

    InventoryAdjustmentResponse addLine(
            Long adjustmentId,
            AddInventoryAdjustmentLineRequest request
    );

    InventoryAdjustmentResponse updateLine(
            Long adjustmentId,
            Long lineId,
            UpdateInventoryAdjustmentLineRequest request
    );

    InventoryAdjustmentResponse removeLine(
            Long adjustmentId,
            Long lineId
    );

    InventoryAdjustmentResponse submitAdjustment(Long adjustmentId);

    InventoryAdjustmentResponse approveAdjustment(Long adjustmentId);

    InventoryAdjustmentResponse rejectAdjustment(
            Long adjustmentId,
            RejectInventoryAdjustmentRequest request
    );

    InventoryAdjustmentResponse postAdjustment(Long adjustmentId);

    InventoryAdjustmentResponse cancelAdjustment(Long adjustmentId);

    InventoryAdjustmentResponse getAdjustmentById(Long adjustmentId);

    List<InventoryAdjustmentResponse> getAdjustmentsByBranch(Long branchId);
}