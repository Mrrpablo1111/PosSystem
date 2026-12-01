package com.sh.sh.pos.system.product.mapper;



import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;

import com.sh.sh.pos.system.product.model.ProductVariantValue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductVariantValueMapper {

        @Mapping(target = "optionValueId", source = "optionValue.id")
        @Mapping(target = "optionName", source = "optionValue.option.name")
        @Mapping(target = "value", source = "optionValue.value")
        ProductVariantValueDTO toDTO(ProductVariantValue variantValue);

        List<ProductVariantValueDTO> toDTOList(
                List<ProductVariantValue> variantValues
        );
}