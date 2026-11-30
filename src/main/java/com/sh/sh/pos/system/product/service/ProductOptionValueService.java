package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.response.ProductOptionValueDTO;

public interface ProductOptionValueService {
    ProductOptionValueDTO create(ProductOptionValueDTO dto);

    ProductOptionValueDTO update(Long id, ProductOptionValueDTO dto);

    void delete(Long id);

    List<ProductOptionValueDTO> findByOption(Long optionId);
}
