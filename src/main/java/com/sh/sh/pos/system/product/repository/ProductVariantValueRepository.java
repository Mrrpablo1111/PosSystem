package com.sh.sh.pos.system.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.product.model.ProductVariantValue;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductVariantValueRepository
        extends JpaRepository<ProductVariantValue, Long> {

    @Query("""
        SELECT pvv
        FROM ProductVariantValue pvv
        JOIN FETCH pvv.optionValue ov
        JOIN FETCH ov.option o
        WHERE pvv.variant.id = :variantId
        ORDER BY pvv.id ASC
    """)
    List<ProductVariantValue> findWithOptionDetailsByVariantId(
            @Param("variantId") Long variantId
    );

    boolean existsByOptionValue_Id(Long optionValueId);


}