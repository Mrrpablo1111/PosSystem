package com.sh.sh.pos.system.inventory.mapper;





import com.sh.sh.pos.system.inventory.model.InventoryTransaction;
import com.sh.sh.pos.system.inventory.dto.response.InventoryTransactionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryTransactionMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")

    @Mapping(target = "variantId", source = "productVariant.id")
    @Mapping(target = "variantName", source = "productVariant.name")

    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")

    @Mapping(target = "warehouseId", source = "warehouse.id")
    @Mapping(target = "warehouseName", source = "warehouse.name")

    @Mapping(target = "performedByName", source = "performedBy.fullName")
    InventoryTransactionDTO toDTO(InventoryTransaction transaction);
    List<InventoryTransactionDTO> toDTOList(
            List<InventoryTransaction> transactions
    );

}

