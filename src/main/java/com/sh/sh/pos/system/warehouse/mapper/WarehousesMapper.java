package com.sh.sh.pos.system.warehouse.mapper;

import java.util.List;


import com.sh.sh.pos.system.warehouse.dto.request.WarehouseCreateRequest;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.warehouse.dto.response.WarehouseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WarehousesMapper {

    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    WarehouseDTO toDTO(Warehouse warehouse);

    List<WarehouseDTO> toDTOList(List<Warehouse> warehouses);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "branch", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Warehouse toEntity(WarehouseCreateRequest request);
}