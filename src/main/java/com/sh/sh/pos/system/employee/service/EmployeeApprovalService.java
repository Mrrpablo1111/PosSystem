
package com.sh.sh.pos.system.employee.service;

import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;

public interface EmployeeApprovalService {

    EmployeeResponse approveEmployee(Long employeeId);

    EmployeeResponse rejectEmployee(
            Long employeeId,
            String reason
    );
}
