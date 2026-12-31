
package com.sh.sh.pos.system.employee.service;

import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.domain.EmployeeApprovalStatus;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;
import com.sh.sh.pos.system.employee.mapper.EmployeeMapper;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.security.principal.UserPrincipal;
import com.sh.sh.pos.system.security.util.SecurityUtil;

import com.sh.sh.pos.system.user.model.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeApprovalServiceImpl implements EmployeeApprovalService {

    private static final int MAX_REJECTION_REASON_LENGTH = 500;

    private static final List<UserRole> APPROVABLE_ROLES = List.of(
            UserRole.ROLE_STORE_MANAGER,
            UserRole.ROLE_BRANCH_MANAGER,
            UserRole.ROLE_BRANCH_CASHIER,
            UserRole.ROLE_WAREHOUSE_MANAGER,
            UserRole.ROLE_WAREHOUSE_STAFF
    );

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final EmployeeMapper employeeMapper;
    private final SecurityUtil securityUtil;

    /**
     * Approve an employee after email verification.
     */
    @Override
    @Transactional
    public EmployeeResponse approveEmployee(Long employeeId) {

        validateEmployeeId(employeeId);

        User employee = findEmployee(employeeId);

        // Ensure the employee belongs to the current administrator's store.
        securityUtil.checkAuthority(employee.getStore());

        // Get and validate the authenticated Store Admin.
        User admin = getAuthenticatedAdmin();

        // Ensure the employee is eligible for approval.
        validateEmployeeForApproval(employee);

        // Assign branch manager only after successful approval.
        if (employee.getRole() == UserRole.ROLE_BRANCH_MANAGER) {
            assignBranchManager(employee);
        }

        LocalDateTime now = LocalDateTime.now();

        employee.setApprovalStatus(EmployeeApprovalStatus.APPROVED);
        employee.setAccountStatus(AccountStatus.ACTIVE);

        employee.setApprovedBy(admin);
        employee.setApprovedAt(now);

        // Clear previous rejection information.
        employee.setRejectedBy(null);
        employee.setRejectedAt(null);
        employee.setRejectionReason(null);

        User savedEmployee = userRepository.save(employee);

        return employeeMapper.toResponse(savedEmployee);
    }

    /**
     * Reject an employee after email verification.
     */
    @Override
    @Transactional
    public EmployeeResponse rejectEmployee(Long employeeId, String reason) {

        validateEmployeeId(employeeId);

        String normalizedReason = normalizeRejectionReason(reason);

        User employee = findEmployee(employeeId);

        // Ensure the employee belongs to the current administrator's store.
        securityUtil.checkAuthority(employee.getStore());

        // Get and validate the authenticated Store Admin.
        User admin = getAuthenticatedAdmin();

        // Ensure the employee is eligible for rejection.
        validateEmployeeForApproval(employee);

        LocalDateTime now = LocalDateTime.now();

        employee.setApprovalStatus(EmployeeApprovalStatus.REJECTED);
        employee.setAccountStatus(AccountStatus.INACTIVE);

        employee.setRejectedBy(admin);
        employee.setRejectedAt(now);
        employee.setRejectionReason(normalizedReason);

        // Clear previous approval information.
        employee.setApprovedBy(null);
        employee.setApprovedAt(null);

        User savedEmployee = userRepository.save(employee);

        return employeeMapper.toResponse(savedEmployee);
    }

    /**
     * Validate employee before approval or rejection.
     */
    private void validateEmployeeForApproval(User employee) {

        if (employee == null) {
            throw new UserException("Employee not found");
        }

        if (!employee.isEmailVerified()) {
            throw new UserException(
                    "Employee must verify email before approval"
            );
        }

        if (employee.getApprovalStatus()
                != EmployeeApprovalStatus.PENDING_APPROVAL) {

            throw new UserException(
                    "Employee is not pending approval"
            );
        }

        if (employee.getAccountStatus() != AccountStatus.PENDING_APPROVAL) {
            throw new UserException(
                    "Employee account is not pending approval"
            );
        }

        if (employee.getRole() == null
                || !APPROVABLE_ROLES.contains(employee.getRole())) {

            throw new UserException(
                    "This employee role cannot be approved"
            );
        }
    }

    /**
     * Assign branch manager after approval.
     */
    private void assignBranchManager(User employee) {

        if (employee.getBranch() == null) {
            throw new UserException(
                    "Branch manager must be assigned to a branch"
            );
        }

        Long branchId = employee.getBranch().getId();

        // Lock the branch row to prevent concurrent manager assignments.
        Branch branch = branchRepository.findByIdForUpdate(branchId)
                .orElseThrow(() ->
                        new UserException("Branch not found")
                );

        // Prevent assigning an employee to a branch in another store.
        if (branch.getStore() == null
                || employee.getStore() == null
                || !branch.getStore().getId()
                .equals(employee.getStore().getId())) {

            throw new UserException(
                    "Employee branch does not belong to the employee store"
            );
        }

        User currentManager = branch.getManager();

        if (currentManager != null
                && !currentManager.getId().equals(employee.getId())) {

            throw new UserException(
                    "This branch already has a branch manager"
            );
        }

        branch.setManager(employee);
        branchRepository.save(branch);
    }

    /**
     * Get authenticated Store Admin.
     */
    private User getAuthenticatedAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof UserPrincipal principal)) {

            throw new UserException(
                    "Authenticated administrator not found"
            );
        }

        User admin = userRepository.findById(principal.getId())
                .orElseThrow(() ->
                        new UserException("Administrator not found")
                );

        if (admin.getRole() != UserRole.ROLE_STORE_ADMIN) {
            throw new UserException(
                    "Only Store Admin can approve or reject employees"
            );
        }

        if (admin.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UserException(
                    "Administrator account is not active"
            );
        }

        return admin;
    }

    private User findEmployee(Long employeeId) {

        return userRepository.findById(employeeId)
                .orElseThrow(() ->
                        new UserException("Employee not found")
                );
    }

    private void validateEmployeeId(Long employeeId) {

        if (employeeId == null || employeeId <= 0) {
            throw new UserException("Invalid employee ID");
        }
    }

    private String normalizeRejectionReason(String reason) {

        if (reason == null || reason.isBlank()) {
            throw new UserException(
                    "Rejection reason is required"
            );
        }

        String normalizedReason = reason.trim();

        if (normalizedReason.length() > MAX_REJECTION_REASON_LENGTH) {
            throw new UserException(
                    "Rejection reason cannot exceed 500 characters"
            );
        }

        return normalizedReason;
    }
}
