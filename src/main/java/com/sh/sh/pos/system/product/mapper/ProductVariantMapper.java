package com.sh.sh.pos.system.product.mapper;


import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;
import com.sh.sh.pos.system.product.model.ProductVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductVariantMapper {

    @Mapping(target = "productId", source = "product.id")
    ProductVariantDTO toDTO(ProductVariant  productVariant);


}
