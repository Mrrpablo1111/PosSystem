package com.sh.sh.pos.system.store.controller;

import java.util.List;

import com.sh.sh.pos.system.employee.dto.request.CreateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.sh.sh.pos.system.domain.StoreStatus;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.store.dto.StoreDTO;
import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.store.service.StoreService;
import com.sh.sh.pos.system.user.service.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Store", description = "Store management endpoints")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stores")
public class StoreController {
	private final StoreService storeService;
	private final UserService userService;

	// Create new Store
	@PostMapping
	public ResponseEntity<StoreDTO> createStore(@Valid @RequestBody StoreDTO storeDTO,
			@RequestHeader("Authorization") String jwt) throws UserException {

		User currentUser = userService.getUserFromJwtToken(jwt);

		return ResponseEntity.ok(storeService.createStore(storeDTO,currentUser));
	}

	// Get Store By ID
	@GetMapping("/{id}")
	public ResponseEntity<StoreDTO> getStoreById(@PathVariable Long id)
			throws UserException {
		return ResponseEntity.ok(storeService.getStoreById(id));
	}
	@PatchMapping("/{id}/deactivate")
	public ResponseEntity<Void> deactivateStore(@PathVariable Long id) throws UserException {
		storeService.deactivateStore(id);
		return ResponseEntity.noContent().build();
	}
	//Get Store By admin user ID
	@GetMapping("/admin")
	public ResponseEntity<StoreDTO> getStoreByAdmin() throws UserException {

		return ResponseEntity.ok(storeService.getStoreByAdminId());
	}

	// Get all stores(admin)
	@GetMapping
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<List<StoreDTO>> getAllStores(@RequestParam(required = false) StoreStatus status) throws UserException {
		return ResponseEntity.ok(storeService.getAllStores(status));
	}

	//Update a Store
	@PutMapping("/{id}")
	public ResponseEntity<StoreDTO> updateStore(@PathVariable Long id, @Valid @RequestBody StoreDTO storeDTO) throws UserException {
		return ResponseEntity.ok(storeService.updateStore(id, storeDTO));
	}



	@PutMapping("/{storeId}/moderate")
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<StoreDTO> moderateStore(@PathVariable Long storeId, @RequestParam StoreStatus status
			) throws UserException {
		return ResponseEntity.ok(storeService.moderateStore(storeId, status));
	}

	// Get Store By employee user ID
	@GetMapping("/employee")
	public ResponseEntity<StoreDTO> getStoreByEmployee()
			throws UserException {
		return ResponseEntity.ok(storeService.getStoreByEmployee());
	}

	//List Employee belonging to particular store.
	@GetMapping("/{storeId}/employee/list")
	@PreAuthorize("hasAnyAuthority('ROLE_STORE_MANAGER','ROLE_STORE_ADMIN')")
	public ResponseEntity<List<UserDTO>> getStoreEmployeeList(@PathVariable Long storeId) throws UserException{

		return ResponseEntity.ok(storeService.getEmployeesByStore(storeId));
	}

	@PostMapping("/{storeId}/employees")
	@PreAuthorize(
			"hasAnyAuthority('ROLE_STORE_MANAGER', " +
					"'ROLE_STORE_ADMIN', 'ROLE_ADMIN')"
	)
	public ResponseEntity<EmployeeResponse> addEmployeeToStore(
			@PathVariable Long storeId,
			@Valid @RequestBody CreateEmployeeRequest request
	) {

		EmployeeResponse response =
				storeService.addEmployee(storeId, request);

		return ResponseEntity.status(201).body(response);
	}

}
