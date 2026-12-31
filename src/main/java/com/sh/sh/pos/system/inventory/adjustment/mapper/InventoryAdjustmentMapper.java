
package com.sh.sh.pos.system.inventory.adjustment.mapper;

import com.sh.sh.pos.system.inventory.adjustment.dto.response.InventoryAdjustmentLineResponse;
import com.sh.sh.pos.system.inventory.adjustment.dto.response.InventoryAdjustmentResponse;
import com.sh.sh.pos.system.inventory.adjustment.model.InventoryAdjustment;
import com.sh.sh.pos.system.inventory.adjustment.model.InventoryAdjustmentLine;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface InventoryAdjustmentMapper {

    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    @Mapping(target = "warehouseId", source = "warehouse.id")
    @Mapping(target = "warehouseName", source = "warehouse.name")
    @Mapping(target = "createdById", source = "createdBy.id")
    @Mapping(target = "createdByName", source = "createdBy.fullName")
    @Mapping(target = "submittedById", source = "submittedBy.id")
    @Mapping(target = "approvedById", source = "approvedBy.id")
    @Mapping(target = "rejectedById", source = "rejectedBy.id")
    @Mapping(target = "postedById", source = "postedBy.id")
    InventoryAdjustmentResponse toResponse(InventoryAdjustment adjustment);

    List<InventoryAdjustmentResponse> toResponseList(
            List<InventoryAdjustment> adjustments
    );

    @Mapping(target = "inventoryId", source = "inventory.id")
    @Mapping(target = "productId", source = "inventory.product.id")
    @Mapping(target = "productName", source = "inventory.product.name")
    @Mapping(target = "sku", source = "inventory.product.sku")
    @Mapping(target = "variantId", source = "inventory.productVariant.id")
    @Mapping(target = "variantName", source = "inventory.productVariant.name")
    @Mapping(target = "warehouseId", source = "inventory.warehouse.id")
    InventoryAdjustmentLineResponse toLineResponse(
            InventoryAdjustmentLine line
    );

    List<InventoryAdjustmentLineResponse> toLineResponseList(
            List<InventoryAdjustmentLine> lines
    );
}
