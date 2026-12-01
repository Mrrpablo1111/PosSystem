package com.sh.sh.pos.system.product.mapper;


import com.sh.sh.pos.system.category.model.Category;
import com.sh.sh.pos.system.product.dto.response.ProductDTO;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.supplier.model.Supplier;
import org.mapstruct.*;
import org.mapstruct.BeanMapping;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
        componentModel = "spring",
        uses = {ProductVariantMapper.class}
)
public interface ProductMapper {
    //Entity to Dto
    @Mapping(target = "supplierId", source = "supplier.id")
    @Mapping(target = "supplierName", source = "supplier.name")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "storeId", source = "store.id")
    @Mapping(target = "variants", source = "variants")
    ProductDTO toDTO(Product product);

    // RequestDTO to Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", source = "dto.name")
    @Mapping(target = "description", source = "dto.description")
    @Mapping(target = "brand", source = "dto.brand")
    @Mapping(target = "store", source = "store")
    @Mapping(target = "supplier", source = "supplier")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "options", ignore = true)
    Product toEntity( ProductDTO dto,
                      Store store,
                      Category category,
                      Supplier supplier);

    //Update existing product
    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "supplier", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "options", ignore = true)
    void updateEntity(ProductDTO dto,
                      @MappingTarget Product product);

}