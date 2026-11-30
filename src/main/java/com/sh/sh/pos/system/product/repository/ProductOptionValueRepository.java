package com.sh.sh.pos.system.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.product.model.ProductOptionValue;

public interface ProductOptionValueRepository
        extends JpaRepository<ProductOptionValue, Long> {
    boolean existsByOptionIdAndValue(Long optionId, String value);

    List<ProductOptionValue> findByOptionId(Long optionId);

}