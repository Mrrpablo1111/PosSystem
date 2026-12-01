package com.sh.sh.pos.system.product.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.product.model.ProductOption;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductOptionRepository
        extends JpaRepository<ProductOption, Long> {

    @Query("""
        SELECT DISTINCT o
        FROM ProductOption o
        LEFT JOIN FETCH o.values
        WHERE o.product.id = :productId
        ORDER BY o.id ASC
    """)
    List<ProductOption> findAllWithValuesByProductId(
            @Param("productId") Long productId
    );

    Optional<ProductOption> findByIdAndProductId(
            Long id,
            Long productId
    );

    boolean existsByProduct_IdAndNameIgnoreCase(
            Long productId,
            String name
    );

    boolean existsByProduct_IdAndNameIgnoreCaseAndIdNot(
            Long productId,
            String name,
            Long id
    );
}