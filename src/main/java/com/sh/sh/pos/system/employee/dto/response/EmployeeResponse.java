
package com.sh.sh.pos.system.employee.dto.response;

import java.time.LocalDateTime;

import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.domain.EmployeeApprovalStatus;
import com.sh.sh.pos.system.domain.UserRole;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EmployeeResponse {

    private Long id;

    private String fullName;
    private String email;
    private String phone;

    private UserRole role;

    // Store information
    private Long storeId;
    private String storeName;

    // Branch information
    private Long branchId;
    private String branchName;

    // Account information
    private AccountStatus accountStatus;

    // Email verification
    private boolean emailVerified;
    private LocalDateTime verifiedAt;

    // Admin approval
    private EmployeeApprovalStatus approvalStatus;

    private Long approvedById;
    private String approvedByName;
    private LocalDateTime approvedAt;

    // Admin rejection
    private Long rejectedById;
    private String rejectedByName;
    private LocalDateTime rejectedAt;
    private String rejectionReason;

    // Audit information
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;
}
