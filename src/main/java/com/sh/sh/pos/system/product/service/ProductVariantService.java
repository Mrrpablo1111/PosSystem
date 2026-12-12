package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.GenerateVariantsRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantGenerationResultDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantUpdateRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantsRequestDTO;
import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;

public interface ProductVariantService {
    ProductVariantDTO create(
            Long productId,
            ProductVariantsRequestDTO request
    );

    ProductVariantDTO update(
            Long id,
            ProductVariantUpdateRequestDTO request
    );

    ProductVariantGenerationResultDTO generateVariants(
            Long productId,
            GenerateVariantsRequestDTO request
    );

    ProductVariantDTO get(Long id);

    List<ProductVariantDTO> getByProduct(Long productId);

    void delete(Long id);
}
