package com.sh.sh.pos.system.barcode.mapper;

import com.sh.sh.pos.system.barcode.dto.request.ProductBarcodeCreateRequest;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.barcode.model.ProductBarcode;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.barcode.dto.response.ProductBarcodeDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ProductBarcodeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", source = "product.store.id")
    @Mapping(target = "product", source = "product")
    @Mapping(target = "variant", source = "variant")
    @Mapping(target = "barcode", source = "request.barcode")
    @Mapping(target = "format", source = "request.format")
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "note", source = "request.note")
    @Mapping(target = "primary", source = "request.primary")
    @Mapping(target = "active", source = "request.active")
    @Mapping(target = "createdAt", ignore = true)
    ProductBarcode toEntity(
            ProductBarcodeCreateRequest request,
            Product product,
            ProductVariant variant
    );

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "variantId", source = "variant.id")
    @Mapping(target = "variantName", source = "variant.name")
    @Mapping(
            target = "source",
            expression = "java(entity.getSource() == null ? null : entity.getSource().name())"
    )
    ProductBarcodeDTO toDTO(ProductBarcode entity);
}