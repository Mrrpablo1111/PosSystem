package com.sh.sh.pos.system.branch.service;

import java.nio.file.AccessDeniedException;
import java.util.List;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.branch.dto.BranchDTO;

public interface BranchService {

	BranchDTO createBranch(BranchDTO branchDTO) throws AccessDeniedException;

	BranchDTO updateBranch(Long id, BranchDTO branchDTO) throws AccessDeniedException;

	List<BranchDTO> getAllBranchesByStoreId(Long storeId) throws AccessDeniedException;

	BranchDTO getBranchById(Long id) throws AccessDeniedException;

	void deleteBranch(Long id) throws AccessDeniedException;
	
}