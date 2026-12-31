package com.sh.sh.pos.system.branch.repository;

import java.util.List;
import java.util.Optional;

import com.sh.sh.pos.system.domain.BranchStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.branch.model.Branch;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BranchRepository extends JpaRepository<Branch, Long> {
	// Find all branches belonging to a store
	List<Branch> findByStore_Id(Long storeId);

	// Find a branch within a particular store
	Optional<Branch> findByIdAndStore_Id(Long id, Long storeId);

	// Check duplicate branch name within a store
	boolean existsByNameAndStore_Id(String name, Long storeId);

	boolean existsByNameAndStore_IdAndIdNot(
			String name,
			Long storeId,
			Long id
	);

	@Query("""
    SELECT b.id FROM Branch b
    """)
	List<Long> findAllBranchIds();

	@Query("""
    SELECT b.id FROM Branch b
    WHERE b.store.id = :storeId
    """)
	List<Long> findBranchIdsByStoreId(
			@Param("storeId") Long storeId
	);

	@Query("""
    SELECT b.id FROM Branch b
    WHERE b.manager.id = :managerId
    """)
	List<Long> findBranchIdsByManagerId(
			@Param("managerId") Long managerId
	);

	// Find branches assigned to a manager
	List<Branch> findByManager_Id(Long managerId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
    SELECT b FROM Branch b
    JOIN FETCH b.store
    WHERE b.id = :branchId
""")
	Optional<Branch> findByIdForUpdate(
			@Param("branchId") Long branchId
	);

	long countByStore_IdAndStatus(
			Long storeId,
			BranchStatus status
	);
}
