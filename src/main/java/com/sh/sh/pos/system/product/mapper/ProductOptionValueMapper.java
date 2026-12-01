package com.sh.sh.pos.system.product.mapper;

import com.sh.sh.pos.system.product.dto.request.ProductOptionValueCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionValueUpdateRequest;
import com.sh.sh.pos.system.product.model.ProductOption;
import com.sh.sh.pos.system.product.model.ProductOptionValue;
import com.sh.sh.pos.system.product.dto.response.ProductOptionValueDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy =
                NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductOptionValueMapper {

    @Mapping(target = "optionId", source = "option.id")
    ProductOptionValueDTO toDTO(ProductOptionValue value);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "option", source = "option")
    @Mapping(target = "value", source = "request.value")
    ProductOptionValue toEntity(
            ProductOptionValueCreateRequest request,
            ProductOption option
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "option", ignore = true)
    void updateEntity(
            ProductOptionValueUpdateRequest request,
            @MappingTarget ProductOptionValue value
    );
}
