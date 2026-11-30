package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;

public interface ProductVariantValueService {
    void addValues(Long variantId,
                   List<Long> optionValueIds);

    List<ProductVariantValueDTO> findByVariant(Long variantId);

}
