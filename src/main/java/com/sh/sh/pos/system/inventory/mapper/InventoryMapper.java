
package com.sh.sh.pos.system.inventory.mapper;

import java.util.List;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.inventory.dto.request.InventoryCreateRequest;
import com.sh.sh.pos.system.inventory.dto.response.InventoryDTO;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.warehouse.model.Warehouse;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    /*
     * Create Request -> Inventory Entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "branch", source = "branch")
    @Mapping(target = "product", source = "product")
    @Mapping(target = "warehouse", source = "warehouse")
    @Mapping(target = "productVariant", source = "variant")
    @Mapping(target = "quantity", constant = "0")
    @Mapping(target = "reservedQuantity", constant = "0")
    @Mapping(target = "reorderLevel", source = "request.reorderLevel")
    @Mapping(target = "lowStockAlert", source = "request.lowStockAlert")
    @Mapping(target = "lastUpdate", ignore = true)
    @Mapping(target = "version", ignore = true)
    Inventory toEntity(
            InventoryCreateRequest request,
            Branch branch,
            Product product,
            Warehouse warehouse,
            ProductVariant variant
    );

    /*
     * Inventory Entity -> Response DTO
     */
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "warehouseId", source = "warehouse.id")
    @Mapping(target = "warehouseName", source = "warehouse.name")
    @Mapping(target = "variantId", source = "productVariant.id")
    @Mapping(target = "variantName", source = "productVariant.name")
    @Mapping(
            target = "availableQuantity",
            expression = "java(inventory.getAvailableQuantity())"
    )
    @Mapping(
            target = "lowStock",
            expression = "java(inventory.isLowStock())"
    )
    @Mapping(target = "adjustmentNote", ignore = true)
    InventoryDTO toDTO(Inventory inventory);

    List<InventoryDTO> toDTOList(List<Inventory> inventories);
}
