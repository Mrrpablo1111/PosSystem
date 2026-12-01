package com.sh.sh.pos.system.price.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.price.model.PriceGroup;

public interface PriceGroupRepository extends JpaRepository<PriceGroup, Long> {
    Optional<PriceGroup> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
