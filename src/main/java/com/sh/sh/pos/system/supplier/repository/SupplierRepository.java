
package com.sh.sh.pos.system.supplier.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.supplier.model.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    // Find supplier by ID within a specific store.
    Optional<Supplier> findByIdAndStore_Id(
            Long id,
            Long storeId
    );

    // Find supplier by code within a specific store.
    Optional<Supplier> findByCodeAndStore_Id(
            String code,
            Long storeId
    );

    // Check duplicate supplier code within a specific store.
    boolean existsByCodeAndStore_Id(
            String code,
            Long storeId
    );

    // Get all suppliers for a store, alphabetically.
    List<Supplier> findAllByStore_IdOrderByNameAsc(
            Long storeId
    );

   
}
