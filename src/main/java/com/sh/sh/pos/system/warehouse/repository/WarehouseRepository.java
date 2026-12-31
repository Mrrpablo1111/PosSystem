package com.sh.sh.pos.system.warehouse.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.warehouse.model.Warehouse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    boolean existsByBranchIdAndCode(Long branchId, String code);

    boolean existsByBranchIdAndCodeAndIdNot(
            Long branchId,
            String code,
            Long id
    );

    List<Warehouse> findByActiveTrue();

    List<Warehouse> findByBranchIdAndActiveTrue(Long branchId);

    Optional<Warehouse> findByBranchIdAndIsDefaultTrue(Long branchId);

    @Query("""
                SELECT w
                FROM Warehouse w
                WHERE w.branch.id = :branchId
                  AND w.isDefault = true
                  AND w.active = true
            """)
    Optional<Warehouse> findByBranchIdAndIsDefaultTrueAndActiveTrue(
            Long branchId
    );
    Optional<Warehouse> findByIdAndBranchStoreIdAndActiveTrue(
            Long id,
            Long storeId
    );
    @Query("""
    SELECT COUNT(w)
    FROM Warehouse w
    WHERE w.branch.store.id = :storeId
      AND w.active = true
""")
    long countActiveWarehousesByStoreId(
            @Param("storeId") Long storeId
    );


}
