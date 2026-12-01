package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.ProductOptionCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionUpdateRequest;
import com.sh.sh.pos.system.product.dto.response.ProductOptionDTO;

public interface ProductOptionService {

    ProductOptionDTO create(ProductOptionCreateRequest request);

    ProductOptionDTO update(Long id, ProductOptionUpdateRequest request);

    void delete(Long id);

    List<ProductOptionDTO> findByProduct(Long productId);
    
}
