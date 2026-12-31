package com.sh.sh.pos.system.inventory.adjustment.dto.response;

import com.sh.sh.pos.system.domain.InventoryAdjustmentStatus;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class InventoryAdjustmentResponse {

    private Long id;
    private String adjustmentNumber;

    private Long branchId;
    private String branchName;

    private Long warehouseId;
    private String warehouseName;

    private String reason;
    private String note;
    private String rejectionReason;

    private InventoryAdjustmentStatus status;

    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;

    private Long submittedById;
    private LocalDateTime submittedAt;

    private Long approvedById;
    private LocalDateTime approvedAt;

    private Long rejectedById;
    private LocalDateTime rejectedAt;

    private Long postedById;
    private LocalDateTime postedAt;

    private Long version;

    private List<InventoryAdjustmentLineResponse> lines;
}