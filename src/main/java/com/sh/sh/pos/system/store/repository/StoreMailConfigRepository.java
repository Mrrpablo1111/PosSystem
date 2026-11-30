package com.sh.sh.pos.system.store.repository;

import java.util.Optional;
 
import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.store.model.StoreMailConfig;
 

public interface StoreMailConfigRepository extends JpaRepository<StoreMailConfig, Long> {
 
    Optional<StoreMailConfig> findByStoreId(Long storeId);
 
    Optional<StoreMailConfig> findByStoreIdAndActiveTrue(Long storeId);
}
 