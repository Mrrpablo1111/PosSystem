package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.ProductOptionValueCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionValueUpdateRequest;
import com.sh.sh.pos.system.product.dto.response.ProductOptionValueDTO;

public interface ProductOptionValueService {
    ProductOptionValueDTO create(Long optionId, ProductOptionValueCreateRequest request);

    ProductOptionValueDTO update(
            Long optionId,
            Long id,
            ProductOptionValueUpdateRequest request
    );

    void delete(Long optionId, Long id);

    List<ProductOptionValueDTO> findByOption(Long optionId);
}
