package com.sh.sh.pos.system.employee.controller;

import java.util.List;

import com.sh.sh.pos.system.domain.EmployeeApprovalStatus;
import com.sh.sh.pos.system.employee.dto.request.RejectEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.request.TransferEmployeeBranchRequest;
import com.sh.sh.pos.system.employee.service.EmployeeApprovalService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.employee.dto.request.CreateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.request.UpdateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;
import com.sh.sh.pos.system.employee.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {

	private final EmployeeService employeeService;
	private final EmployeeApprovalService employeeApprovalService;

	@PostMapping("/store/{storeId}")
	@PreAuthorize("hasAnyAuthority('ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER')")
	public ResponseEntity<EmployeeResponse> createStoreEmployee(
			@PathVariable Long storeId,
			@Valid @RequestBody CreateEmployeeRequest request) {

		EmployeeResponse response =
				employeeService.createStoreEmployee(request, storeId);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/branch/{branchId}")
	@PreAuthorize("hasAnyAuthority('ROLE_BRANCH_ADMIN', 'ROLE_BRANCH_MANAGER')")
	public ResponseEntity<EmployeeResponse> createBranchEmployee(
			@PathVariable Long branchId,
			@Valid @RequestBody CreateEmployeeRequest request) {

		EmployeeResponse response =
				employeeService.createBranchEmployee(request, branchId);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PutMapping("/{employeeId}")
	@PreAuthorize("""
        hasAnyAuthority(
            'ROLE_STORE_ADMIN',
            'ROLE_STORE_MANAGER',
            'ROLE_BRANCH_ADMIN',
            'ROLE_BRANCH_MANAGER'
        )
        """)
	public ResponseEntity<EmployeeResponse> updateEmployee(
			@PathVariable Long employeeId,
			@Valid @RequestBody UpdateEmployeeRequest request) {

		EmployeeResponse response =
				employeeService.updateEmployee(employeeId, request);

		return ResponseEntity.ok(response);
	}

	@DeleteMapping("/{employeeId}")
	@PreAuthorize("hasAnyAuthority('ROLE_STORE_ADMIN', 'ROLE_BRANCH_ADMIN')")
	public ResponseEntity<Void> deleteEmployee(
			@PathVariable Long employeeId) {

		employeeService.deleteEmployee(employeeId);

		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{employeeId}")
	@PreAuthorize("""
        hasAnyAuthority(
            'ROLE_STORE_ADMIN',
            'ROLE_STORE_MANAGER',
            'ROLE_BRANCH_ADMIN',
            'ROLE_BRANCH_MANAGER'
        )
        """)
	public ResponseEntity<EmployeeResponse> findEmployeeById(
			@PathVariable Long employeeId) {

		return ResponseEntity.ok(
				employeeService.findEmployeeById(employeeId)
		);
	}

	@GetMapping("/store/{storeId}")
	@PreAuthorize("hasAnyAuthority('ROLE_STORE_ADMIN', 'ROLE_STORE_MANAGER')")
	public ResponseEntity<List<EmployeeResponse>> findStoreEmployees(
			@PathVariable Long storeId,
			@RequestParam(required = false) UserRole role) {

		return ResponseEntity.ok(
				employeeService.findByStoreEmployees(storeId, role)
		);
	}

	@GetMapping("/branch/{branchId}")
	@PreAuthorize("hasAnyAuthority('ROLE_BRANCH_ADMIN', 'ROLE_BRANCH_MANAGER')")
	public ResponseEntity<List<EmployeeResponse>> findBranchEmployees(
			@PathVariable Long branchId,
			@RequestParam(required = false) UserRole role) {

		return ResponseEntity.ok(
				employeeService.findByBranchEmployees(branchId, role)
		);
	}

	@PutMapping("/{employeeId}/transfer-branch")
	public ResponseEntity<EmployeeResponse> transferEmployeeBranch(
			@PathVariable Long employeeId,
			@Valid @RequestBody TransferEmployeeBranchRequest request) {

		EmployeeResponse response =
				employeeService.transferEmployeeBranch(
						employeeId,
						request.getBranchId()
				);

		return ResponseEntity.ok(response);
	}


	@PostMapping("/{employeeId}/approve")
	@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
	public ResponseEntity<EmployeeResponse> approveEmployee(
			@PathVariable Long employeeId) {

		return ResponseEntity.ok(
				employeeApprovalService.approveEmployee(employeeId)
		);
	}

	@PostMapping("/{employeeId}/reject")
	@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
	public ResponseEntity<EmployeeResponse> rejectEmployee(
			@PathVariable Long employeeId,
			@Valid @RequestBody RejectEmployeeRequest request) {

		return ResponseEntity.ok(
				employeeApprovalService.rejectEmployee(
						employeeId,
						request.getReason()
				)
		);
	}

}