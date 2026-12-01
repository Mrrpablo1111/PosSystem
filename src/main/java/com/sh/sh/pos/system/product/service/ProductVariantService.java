package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;

public interface ProductVariantService {
    ProductVariantDTO create(ProductVariantDTO dto);

    ProductVariantDTO update(Long id, ProductVariantDTO dto);

    ProductVariantDTO get(Long id);

    List<ProductVariantDTO> getByProduct(Long productId);

    void delete(Long id);
}
