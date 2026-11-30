package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.BarcodeLookupDTO;
import com.sh.sh.pos.system.product.dto.ProductBarcodeDTO;

public interface ProductBarcodeService {

    ProductBarcodeDTO create(ProductBarcodeDTO dto);

    ProductBarcodeDTO update(Long id, ProductBarcodeDTO dto);

    void delete(Long id);

    List<ProductBarcodeDTO> getByProduct(Long productId);

    List<ProductBarcodeDTO> getByVariant(Long variantId);

    /** POS register resolution: any barcode → the sellable item + price. */
    BarcodeLookupDTO lookup(String barcode);
}
