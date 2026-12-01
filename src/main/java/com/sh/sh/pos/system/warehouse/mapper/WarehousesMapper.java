package com.sh.sh.pos.system.warehouse.mapper;

import java.util.List;


import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.warehouse.dto.WarehouseDTO;

public class WarehousesMapper {
    private WarehousesMapper() {}
    public static WarehouseDTO toDTO(Warehouse warehouse){
        if(warehouse == null) return null;
        return WarehouseDTO.builder()
                .id(warehouse.getId())
                .code(warehouse.getCode())
                .name(warehouse.getName())
                .address(warehouse.getAddress())
                .description(warehouse.getDescription())
                .isDefault(warehouse.getIsDefault())
                .active(warehouse.getActive())
                .branchId(warehouse.getBranch().getId())
                .branchName(warehouse.getBranch().getName())
                .build();
    }
    public static List<WarehouseDTO> toDTOList(List<Warehouse> warehouses){
        return warehouses.stream()
                .map(WarehousesMapper::toDTO)
                .toList();
    }
}
