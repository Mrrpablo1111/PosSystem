package com.sh.sh.pos.system.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.product.model.ProductVariantValue;

public interface ProductVariantValueRepository
        extends JpaRepository<ProductVariantValue, Long> {

    List<ProductVariantValue> findByVariantId(Long variantId);

    /**
     * Check whether an option value is being used by any product variant.
     */
    boolean existsByOptionValue_Id(Long optionValueId);
}