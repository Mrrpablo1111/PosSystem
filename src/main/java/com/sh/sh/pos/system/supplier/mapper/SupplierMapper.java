
package com.sh.sh.pos.system.supplier.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.sh.sh.pos.system.supplier.dto.SupplierDTO;
import com.sh.sh.pos.system.supplier.dto.request.SupplierCreateRequest;
import com.sh.sh.pos.system.supplier.dto.request.SupplierUpdateRequest;
import com.sh.sh.pos.system.supplier.model.Supplier;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface SupplierMapper {

    /*
     * Entity -> Response DTO
     */
    @Mapping(target = "storeId", source = "store.id")
    SupplierDTO toDTO(Supplier supplier);

    /*
     * Create Request -> Entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "openingBalance", ignore = true)
    @Mapping(target = "currentBalance", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Supplier toEntity(SupplierCreateRequest request);

    /*
     * Update Request -> Existing Entity
     */
    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "openingBalance", ignore = true)
    @Mapping(target = "currentBalance", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            SupplierUpdateRequest request,
            @MappingTarget Supplier supplier
    );
}
