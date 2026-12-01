package com.sh.sh.pos.system.product.mapper;


import com.sh.sh.pos.system.product.dto.request.ProductVariantUpdateRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantsRequestDTO;
import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = ProductVariantValueMapper.class,
        nullValuePropertyMappingStrategy =
                NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductVariantMapper {

    // Entity -> Response DTO
    @Mapping(target = "productId", source = "product.id")
    ProductVariantDTO toDTO(ProductVariant variant);

    // Entity list -> Response DTO list
    List<ProductVariantDTO> toDTOList(List<ProductVariant> variants);

    // Create request -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", source = "product")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "sku", source = "request.sku")
    @Mapping(target = "barcode", source = "request.barcode")
    @Mapping(target = "costPrice", source = "request.costPrice")
    @Mapping(target = "sellingPrice", source = "request.sellingPrice")
    @Mapping(target = "values", ignore = true)
    @Mapping(target = "itemCode", ignore = true)
    @Mapping(target = "active", constant = "true")
    ProductVariant toEntity(
            ProductVariantsRequestDTO request,
            Product product
    );

    // Update request -> Existing entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "values", ignore = true)
    @Mapping(target = "itemCode", ignore = true)
    @Mapping(target = "sku", ignore = true)
    @Mapping(target = "barcode", ignore = true)
    void updateEntity(
            ProductVariantUpdateRequestDTO request,
            @MappingTarget ProductVariant variant
    );
}