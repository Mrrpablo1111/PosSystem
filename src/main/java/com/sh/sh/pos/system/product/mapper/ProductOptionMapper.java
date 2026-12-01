package com.sh.sh.pos.system.product.mapper;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.ProductOptionCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionUpdateRequest;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductOption;
import com.sh.sh.pos.system.product.dto.response.ProductOptionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        uses = ProductOptionValueMapper.class,
        nullValuePropertyMappingStrategy =
                NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductOptionMapper {

    @Mapping(target = "productId", source = "product.id")
    ProductOptionDTO toDTO(ProductOption option);

    List<ProductOptionDTO> toDTOList(List<ProductOption> options);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", source = "product")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "values", ignore = true)
    ProductOption toEntity(
            ProductOptionCreateRequest request,
            Product product
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "values", ignore = true)
    void updateEntity(
            ProductOptionUpdateRequest request,
            @MappingTarget ProductOption option
    );
}