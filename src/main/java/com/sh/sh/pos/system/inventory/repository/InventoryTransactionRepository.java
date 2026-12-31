
package com.sh.sh.pos.system.inventory.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sh.sh.pos.system.inventory.model.InventoryTransaction;

public interface InventoryTransactionRepository
        extends JpaRepository<InventoryTransaction, Long> {

    @Query("""
        SELECT t
        FROM InventoryTransaction t
        WHERE t.id = :transactionId
          AND t.branch.id IN :branchIds
        """)
    Optional<InventoryTransaction> findByIdAndAuthorizedBranches(
            @Param("transactionId") Long transactionId,
            @Param("branchIds") List<Long> branchIds
    );

    @Query("""
        SELECT t
        FROM InventoryTransaction t
        WHERE t.branch.id IN :branchIds
        ORDER BY t.createdAt DESC
        """)
    Page<InventoryTransaction> findAllByAuthorizedBranches(
            @Param("branchIds") List<Long> branchIds,
            Pageable pageable
    );

    @Query("""
        SELECT t
        FROM InventoryTransaction t
        WHERE t.branch.id IN :branchIds
          AND t.product.id = :productId
        ORDER BY t.createdAt DESC
        """)
    List<InventoryTransaction> findByAuthorizedBranchesAndProduct(
            @Param("branchIds") List<Long> branchIds,
            @Param("productId") Long productId
    );

    @Query("""
        SELECT t
        FROM InventoryTransaction t
        WHERE t.branch.id IN :branchIds
          AND t.warehouse.id = :warehouseId
        ORDER BY t.createdAt DESC
        """)
    List<InventoryTransaction> findByAuthorizedBranchesAndWarehouse(
            @Param("branchIds") List<Long> branchIds,
            @Param("warehouseId") Long warehouseId
    );

    @Query("""
        SELECT t
        FROM InventoryTransaction t
        WHERE t.branch.id IN :branchIds
          AND t.product.id = :productId
          AND t.warehouse.id = :warehouseId
        ORDER BY t.createdAt DESC
        """)
    List<InventoryTransaction> findByAuthorizedBranchesAndProductAndWarehouse(
            @Param("branchIds") List<Long> branchIds,
            @Param("productId") Long productId,
            @Param("warehouseId") Long warehouseId
    );

    @Query("""
        SELECT t
        FROM InventoryTransaction t
        WHERE t.branch.id IN :branchIds
          AND t.referenceType = :referenceType
          AND t.referenceId = :referenceId
        ORDER BY t.createdAt DESC
        """)
    List<InventoryTransaction> findByAuthorizedBranchesAndReference(
            @Param("branchIds") List<Long> branchIds,
            @Param("referenceType") String referenceType,
            @Param("referenceId") Long referenceId
    );

    @Query("""
        SELECT t
        FROM InventoryTransaction t
        WHERE t.branch.id IN :branchIds
          AND t.createdAt >= :from
          AND t.createdAt < :toExclusive
        ORDER BY t.createdAt DESC
        """)
    List<InventoryTransaction> findByAuthorizedBranchesAndDateRange(
            @Param("branchIds") List<Long> branchIds,
            @Param("from") LocalDateTime from,
            @Param("toExclusive") LocalDateTime toExclusive
    );

    /*
     * Calculate net quantity from the append-only transaction ledger.
     * Incoming quantities must be positive.
     * Outgoing quantities must be negative.
     */
    @Query("""
        SELECT COALESCE(SUM(t.quantity), 0)
        FROM InventoryTransaction t
        WHERE t.branch.id IN :branchIds
          AND t.product.id = :productId
          AND t.warehouse.id = :warehouseId
          AND (
                (:variantId IS NULL AND t.productVariant IS NULL)
                OR
                (:variantId IS NOT NULL AND t.productVariant.id = :variantId)
          )
        """)
    Long sumNetQuantity(
            @Param("branchIds") List<Long> branchIds,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId,
            @Param("warehouseId") Long warehouseId
    );
}
