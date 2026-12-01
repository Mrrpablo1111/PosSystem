package com.sh.sh.pos.system.branch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.branch.model.Branch;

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

	// Find branches assigned to a manager
	List<Branch> findByManager_Id(Long managerId);
	
}
