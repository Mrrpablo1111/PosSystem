
package com.sh.sh.pos.system.employee.service;

import java.util.List;

import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.employee.dto.request.CreateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.request.UpdateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;

public interface EmployeeService {

	EmployeeResponse createStoreEmployee(
			CreateEmployeeRequest request,
			Long storeId
	);

	EmployeeResponse createBranchEmployee(
			CreateEmployeeRequest request,
			Long branchId
	);

	EmployeeResponse updateEmployee(
			Long employeeId,
			UpdateEmployeeRequest request
	);

	EmployeeResponse transferEmployeeBranch(
			Long employeeId,
			Long branchId
	);

	void deleteEmployee(Long employeeId);

	EmployeeResponse findEmployeeById(Long employeeId);

	List<EmployeeResponse> findByStoreEmployees(
			Long storeId,
			UserRole role
	);

	List<EmployeeResponse> findByBranchEmployees(
			Long branchId,
			UserRole role
	);
}
