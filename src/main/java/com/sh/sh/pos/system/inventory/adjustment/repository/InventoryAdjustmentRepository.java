
package com.sh.sh.pos.system.inventory.adjustment.repository;

import java.util.List;
import java.util.Optional;

import com.sh.sh.pos.system.domain.InventoryAdjustmentStatus;
import com.sh.sh.pos.system.inventory.adjustment.model.InventoryAdjustment;


import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryAdjustmentRepository
        extends JpaRepository<InventoryAdjustment, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a
        FROM InventoryAdjustment a
        WHERE a.id = :id
          AND a.branch.id IN :branchIds
    """)
    Optional<InventoryAdjustment> findByIdAndAuthorizedBranchesForUpdate(
            @Param("id") Long id,
            @Param("branchIds") java.util.List<Long> branchIds
    );

    @Query("""
        SELECT a
        FROM InventoryAdjustment a
        WHERE a.branch.id IN :branchIds
        ORDER BY a.createdAt DESC
    """)
    Page<InventoryAdjustment> findAllByAuthorizedBranches(
            @Param("branchIds") java.util.List<Long> branchIds,
            Pageable pageable
    );

    @Query("""
        SELECT a
        FROM InventoryAdjustment a
        WHERE a.branch.id IN :branchIds
          AND a.status = :status
        ORDER BY a.createdAt DESC
    """)
    Page<InventoryAdjustment> findAllByAuthorizedBranchesAndStatus(
            @Param("branchIds") java.util.List<Long> branchIds,
            @Param("status") InventoryAdjustmentStatus status,
            Pageable pageable
    );

    boolean existsByAdjustmentNumberAndBranch_Id(
            String adjustmentNumber,
            Long branchId
    );


    @EntityGraph(attributePaths = {
            "branch",
            "warehouse",
            "createdBy",
            "submittedBy",
            "approvedBy",
            "rejectedBy",
            "postedBy",
            "lines",
            "lines.inventory",
            "lines.inventory.product",
            "lines.inventory.productVariant",
            "lines.inventory.warehouse"
    })
    Optional<InventoryAdjustment> findByIdAndBranch_IdIn(
            Long id,
            List<Long> branchIds
    );

    @EntityGraph(attributePaths = {
            "branch",
            "warehouse",
            "createdBy",
            "submittedBy",
            "approvedBy",
            "rejectedBy",
            "postedBy",
            "lines",
            "lines.inventory",
            "lines.inventory.product",
            "lines.inventory.productVariant",
            "lines.inventory.warehouse"
    })
    List<InventoryAdjustment> findAllByBranch_IdOrderByCreatedAtDesc(
            Long branchId
    );
}
