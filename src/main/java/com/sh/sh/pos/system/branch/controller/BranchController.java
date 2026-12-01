package com.sh.sh.pos.system.branch.controller;

import java.nio.file.AccessDeniedException;
import java.util.List;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.sh.sh.pos.system.branch.dto.BranchDTO;
import com.sh.sh.pos.system.branch.service.BranchService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/branches")
public class BranchController {

	private final BranchService branchService;

	// Create branch
	@PostMapping
	public ResponseEntity<BranchDTO> createBranch(
			@Valid @RequestBody BranchDTO branchDTO) throws AccessDeniedException {

		BranchDTO createdBranch = branchService.createBranch(branchDTO);

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(createdBranch);
	}

	// Get branch by ID
	@GetMapping("/{id}")
	public ResponseEntity<BranchDTO> getBranchById(
			@PathVariable Long id) throws AccessDeniedException {

		return ResponseEntity.ok(
				branchService.getBranchById(id)
		);
	}

	// Get all branches belonging to a store
	@GetMapping("/store/{storeId}")
	public ResponseEntity<List<BranchDTO>> getAllBranchesByStoreId(
			@PathVariable Long storeId) throws AccessDeniedException {

		return ResponseEntity.ok(
				branchService.getAllBranchesByStoreId(storeId)
		);
	}

	// Update branch
	@PutMapping("/{id}")
	public ResponseEntity<BranchDTO> updateBranch(
			@PathVariable Long id,
			@Valid @RequestBody BranchDTO branchDTO) throws AccessDeniedException {

		return ResponseEntity.ok(
				branchService.updateBranch(id, branchDTO)
		);
	}

	// Delete branch (soft delete)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteBranch(
			@PathVariable Long id) throws AccessDeniedException {

		branchService.deleteBranch(id);

		return ResponseEntity.noContent().build();
	}
}