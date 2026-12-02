package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.ProductBarcodeCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductBarcodeUpdateRequest;
import com.sh.sh.pos.system.product.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.product.dto.response.ProductBarcodeDTO;

public interface ProductBarcodeService {

    ProductBarcodeDTO create(ProductBarcodeCreateRequest request);

    ProductBarcodeDTO update(
            Long id,
            ProductBarcodeUpdateRequest request
    );

    void delete(Long id);

    List<ProductBarcodeDTO> getByProduct(Long productId);

    List<ProductBarcodeDTO> getByVariant(Long variantId);

    BarcodeLookupDTO lookup(String barcode);
}
