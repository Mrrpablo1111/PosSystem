package com.sh.sh.pos.system.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.product.model.ProductOption;

public interface ProductOptionRepository
        extends JpaRepository<ProductOption, Long> {

    List<ProductOption> findByProductId(Long productId);

}