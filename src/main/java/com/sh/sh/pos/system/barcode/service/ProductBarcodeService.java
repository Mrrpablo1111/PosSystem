package com.sh.sh.pos.system.barcode.service;

import java.util.List;

import com.sh.sh.pos.system.barcode.dto.request.ProductBarcodeCreateRequest;
import com.sh.sh.pos.system.barcode.dto.request.ProductBarcodeUpdateRequest;
import com.sh.sh.pos.system.barcode.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.barcode.dto.response.ProductBarcodeDTO;

public interface ProductBarcodeService {

    ProductBarcodeDTO create(ProductBarcodeCreateRequest request);

    ProductBarcodeDTO update(
            Long id,
            ProductBarcodeUpdateRequest request
    );

    void delete(Long id);

    List<ProductBarcodeDTO> getByProduct(Long productId);

    List<ProductBarcodeDTO> getByVariant(Long variantId);


}
