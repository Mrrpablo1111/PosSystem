
package com.sh.sh.pos.system.user.dto;

import java.time.LocalDateTime;

import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.domain.EmployeeApprovalStatus;
import com.sh.sh.pos.system.domain.UserRole;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserDTO {

	private Long id;

	private String fullName;
	private String email;
	private String phone;

	private UserRole role;

	private Long branchId;
	private String branchName;

	private Long storeId;

	private AccountStatus accountStatus;
	private boolean emailVerified;
	private LocalDateTime verifiedAt;


	// Employee approval
	private EmployeeApprovalStatus approvalStatus;
	private Long approvedById;
	private LocalDateTime approvedAt;


	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime lastLogin;

	private Long rejectedById;
	private LocalDateTime rejectedAt;
	private String rejectionReason;

	public UserDTO(
			Long id,
			String fullName,
			String email,
			UserRole role,
			String branchName,
			LocalDateTime lastLogin
	) {
		this.id = id;
		this.fullName = fullName;
		this.email = email;
		this.role = role;
		this.branchName = branchName;
		this.lastLogin = lastLogin;
	}
}
