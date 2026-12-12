package com.sh.sh.pos.system.product.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.product.model.ProductOptionValue;

public interface ProductOptionValueRepository
        extends JpaRepository<ProductOptionValue, Long> {

    List<ProductOptionValue> findByOption_IdOrderByIdAsc(Long optionId);

    Optional<ProductOptionValue> findByIdAndOption_Id(
            Long id,
            Long optionId
    );


    boolean existsByOption_IdAndValueIgnoreCase(
            Long optionId,
            String value
    );

    boolean existsByOption_IdAndValueIgnoreCaseAndIdNot(
            Long optionId,
            String value,
            Long id
    );

    List<ProductOptionValue> findByOption_IdInOrderByOption_IdAscIdAsc(
            List<Long> optionIds
    );
}