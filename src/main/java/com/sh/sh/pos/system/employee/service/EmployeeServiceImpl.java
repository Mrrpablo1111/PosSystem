
package com.sh.sh.pos.system.employee.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.domain.EmployeeApprovalStatus;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.employee.dto.request.CreateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.request.UpdateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;
import com.sh.sh.pos.system.employee.mapper.EmployeeMapper;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.store.repository.StoreRepository;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final StoreRepository storeRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;
    private final SecurityUtil securityUtil;

    // =========================================================
    // CREATE STORE EMPLOYEE
    // =========================================================

    @Override
    @Transactional
    public EmployeeResponse createStoreEmployee(
            CreateEmployeeRequest request,
            Long storeId) {

        validateCreateRequest(request);

        Store store = findStoreOrThrow(storeId);

        securityUtil.checkAuthority(store);

        validateStoreEmployeeRole(request.getRole());

        String email = normalizeEmail(request.getEmail());

        checkEmailNotExists(email);

        Branch branch = null;

        if (isBranchEmployeeRole(request.getRole())) {

            branch = findBranchOrThrow(request.getBranchId());

            validateBranchBelongsToStore(branch, store);
        }

        User employee = buildEmployee(
                request,
                email,
                store,
                branch
        );

        User savedEmployee = userRepository.save(employee);

        log.info(
                "Employee created: employeeId={}, storeId={}, role={}",
                savedEmployee.getId(),
                storeId,
                savedEmployee.getRole()
        );

        return employeeMapper.toResponse(savedEmployee);
    }

    // =========================================================
    // CREATE BRANCH EMPLOYEE
    // =========================================================

    @Override
    @Transactional
    public EmployeeResponse createBranchEmployee(
            CreateEmployeeRequest request,
            Long branchId) {

        validateCreateRequest(request);

        Branch branch = findBranchOrThrow(branchId);

        securityUtil.checkAuthority(branch);

        Store store = branch.getStore();

        if (store == null) {
            throw new UserException(
                    "Branch is not associated with a store"
            );
        }

        validateBranchEmployeeRole(request.getRole());

        String email = normalizeEmail(request.getEmail());

        checkEmailNotExists(email);

        User employee = buildEmployee(
                request,
                email,
                store,
                branch
        );

        User savedEmployee = userRepository.save(employee);

        log.info(
                "Branch employee created: employeeId={}, branchId={}, role={}",
                savedEmployee.getId(),
                branchId,
                savedEmployee.getRole()
        );

        return employeeMapper.toResponse(savedEmployee);
    }

    // =========================================================
    // UPDATE EMPLOYEE
    // =========================================================

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(
            Long employeeId,
            UpdateEmployeeRequest request) {

        if (request == null) {
            throw new UserException(
                    "Employee information is required"
            );
        }

        User employee = findEmployeeEntityOrThrow(employeeId);

        authorizeEmployee(employee);

        if (request.getFullName() == null
                || request.getFullName().isBlank()) {

            throw new UserException(
                    "Employee full name is required"
            );
        }

        if (request.getEmail() == null
                || request.getEmail().isBlank()) {

            throw new UserException(
                    "Employee email is required"
            );
        }

        String newEmail = normalizeEmail(request.getEmail());

        boolean emailChanged =
                !newEmail.equalsIgnoreCase(employee.getEmail());

        if (emailChanged) {

            checkEmailNotExists(newEmail);

            // Changing email requires email verification again.
            employee.setEmail(newEmail);
            employee.setEmailVerified(false);
            employee.setVerifiedBy(null);
            employee.setVerifiedAt(null);

            employee.setApprovalStatus(
                    EmployeeApprovalStatus.PENDING_VERIFICATION
            );

            employee.setAccountStatus(
                    AccountStatus.PENDING_VERIFICATION
            );

            // Remove previous approval audit.
            employee.setApprovedBy(null);
            employee.setApprovedAt(null);

            employee.setRejectedBy(null);
            employee.setRejectedAt(null);
            employee.setRejectionReason(null);

            // A manager with an unverified new email must not
            // remain the active branch manager.
            removeBranchManagerRelationship(employee);
        }

        employee.setFullName(request.getFullName().trim());

        employee.setPhone(
                request.getPhone() == null
                        || request.getPhone().isBlank()
                        ? null
                        : request.getPhone().trim()
        );

        User savedEmployee = userRepository.save(employee);

        log.info(
                "Employee updated: employeeId={}, emailChanged={}",
                savedEmployee.getId(),
                emailChanged
        );

        return employeeMapper.toResponse(savedEmployee);
    }

    // =========================================================
    // TRANSFER EMPLOYEE
    // =========================================================

    @Override
    @Transactional
    public EmployeeResponse transferEmployeeBranch(
            Long employeeId,
            Long branchId) {

        User employee = findEmployeeEntityOrThrow(employeeId);

        if (!isBranchEmployeeRole(employee.getRole())) {
            throw new UserException(
                    "Only branch-level employees can be transferred"
            );
        }

        if (employee.getApprovalStatus()
                != EmployeeApprovalStatus.APPROVED) {

            throw new UserException(
                    "Only approved employees can be transferred"
            );
        }

        if (employee.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UserException(
                    "Only active employees can be transferred"
            );
        }

        Branch sourceBranch = employee.getBranch();

        if (sourceBranch == null || employee.getStore() == null) {
            throw new UserException(
                    "Employee is not associated with a valid branch and store"
            );
        }

        authorizeEmployee(employee);

        Branch destinationBranch = findBranchOrThrow(branchId);

        securityUtil.checkAuthority(destinationBranch);

        validateBranchBelongsToStore(
                destinationBranch,
                employee.getStore()
        );

        if (sourceBranch.getId().equals(destinationBranch.getId())) {
            throw new UserException(
                    "Employee already belongs to this branch"
            );
        }

        if (employee.getRole() == UserRole.ROLE_BRANCH_MANAGER) {

            if (sourceBranch.getManager() == null
                    || !sourceBranch.getManager().getId()
                    .equals(employee.getId())) {

                throw new UserException(
                        "Employee is not the assigned manager of the source branch"
                );
            }

            validateNoExistingBranchManager(destinationBranch);

            sourceBranch.setManager(null);
            destinationBranch.setManager(employee);

            branchRepository.save(sourceBranch);
            branchRepository.save(destinationBranch);
        }

        employee.setBranch(destinationBranch);

        User savedEmployee = userRepository.save(employee);

        log.info(
                "Employee transferred: employeeId={}, sourceBranchId={}, destinationBranchId={}",
                employeeId,
                sourceBranch.getId(),
                destinationBranch.getId()
        );

        return employeeMapper.toResponse(savedEmployee);
    }

    // =========================================================
    // DELETE EMPLOYEE
    // =========================================================

    @Override
    @Transactional
    public void deleteEmployee(Long employeeId) {

        User employee = findEmployeeEntityOrThrow(employeeId);

        authorizeEmployee(employee);

        if (employee.getRole() == UserRole.ROLE_ADMIN) {
            throw new UserException(
                    "System administrator cannot be deleted here"
            );
        }

        if (employee.getRole() == UserRole.ROLE_STORE_ADMIN) {
            throw new UserException(
                    "Store administrator cannot be deleted here"
            );
        }

        removeBranchManagerRelationship(employee);

        userRepository.delete(employee);

        log.info(
                "Employee deleted: employeeId={}, storeId={}",
                employeeId,
                employee.getStore() != null
                        ? employee.getStore().getId()
                        : null
        );
    }

    // =========================================================
    // FIND EMPLOYEE BY ID
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findEmployeeById(Long employeeId) {

        User employee = findEmployeeEntityOrThrow(employeeId);

        authorizeEmployee(employee);

        return employeeMapper.toResponse(employee);
    }

    // =========================================================
    // FIND STORE EMPLOYEES
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByStoreEmployees(
            Long storeId,
            UserRole role) {

        Store store = findStoreOrThrow(storeId);

        securityUtil.checkAuthority(store);

        List<UserRole> allowedRoles = getStoreEmployeeRoles();

        if (role != null && !allowedRoles.contains(role)) {
            throw new UserException(
                    "Invalid employee role for store"
            );
        }

        List<User> employees = role != null
                ? userRepository.findByStoreAndRoleIn(
                store,
                List.of(role)
        )
                : userRepository.findByStoreAndRoleIn(
                store,
                allowedRoles
        );

        return employeeMapper.toResponseList(employees);
    }

    // =========================================================
    // FIND BRANCH EMPLOYEES
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByBranchEmployees(
            Long branchId,
            UserRole role) {

        Branch branch = findBranchOrThrow(branchId);

        securityUtil.checkAuthority(branch);

        List<UserRole> allowedRoles = getBranchEmployeeRoles();

        if (role != null && !allowedRoles.contains(role)) {
            throw new UserException(
                    "Invalid employee role for branch"
            );
        }

        List<User> employees = role != null
                ? userRepository.findByBranchAndRoleIn(
                branch,
                List.of(role)
        )
                : userRepository.findByBranchAndRoleIn(
                branch,
                allowedRoles
        );

        return employeeMapper.toResponseList(employees);
    }

    // =========================================================
    // BUILD EMPLOYEE
    // =========================================================

    private User buildEmployee(
            CreateEmployeeRequest request,
            String email,
            Store store,
            Branch branch) {

        User employee = new User();

        employee.setFullName(request.getFullName().trim());
        employee.setEmail(email);

        employee.setPhone(
                request.getPhone() == null
                        || request.getPhone().isBlank()
                        ? null
                        : request.getPhone().trim()
        );

        employee.setRole(request.getRole());
        employee.setStore(store);
        employee.setBranch(branch);

        employee.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        employee.setEmailVerified(false);

        employee.setApprovalStatus(
                EmployeeApprovalStatus.PENDING_VERIFICATION
        );

        employee.setAccountStatus(
                AccountStatus.PENDING_VERIFICATION
        );

        return employee;
    }

    // =========================================================
    // AUTHORIZATION
    // =========================================================

    private void authorizeEmployee(User employee) {

        if (employee.getBranch() != null) {
            securityUtil.checkAuthority(employee.getBranch());
            return;
        }

        if (employee.getStore() != null) {
            securityUtil.checkAuthority(employee.getStore());
            return;
        }

        throw new UserException(
                "Employee is not associated with an authorized store or branch"
        );
    }

    // =========================================================
    // CREATE VALIDATION
    // =========================================================

    private void validateCreateRequest(
            CreateEmployeeRequest request) {

        if (request == null) {
            throw new UserException(
                    "Employee information is required"
            );
        }

        if (request.getFullName() == null
                || request.getFullName().isBlank()) {

            throw new UserException(
                    "Employee full name is required"
            );
        }

        if (request.getPassword() == null
                || request.getPassword().isBlank()) {

            throw new UserException(
                    "Employee password is required"
            );
        }

        if (request.getEmail() == null
                || request.getEmail().isBlank()) {

            throw new UserException(
                    "Employee email is required"
            );
        }

        if (request.getRole() == null) {
            throw new UserException(
                    "Employee role is required"
            );
        }
    }

    private void validateStoreEmployeeRole(UserRole role) {

        if (!getStoreEmployeeRoles().contains(role)) {
            throw new UserException(
                    "Invalid store employee role"
            );
        }
    }

    private void validateBranchEmployeeRole(UserRole role) {

        if (!getBranchEmployeeRoles().contains(role)) {
            throw new UserException(
                    "Invalid branch employee role"
            );
        }
    }

    private List<UserRole> getStoreEmployeeRoles() {

        return List.of(
                UserRole.ROLE_STORE_MANAGER,
                UserRole.ROLE_BRANCH_MANAGER,
                UserRole.ROLE_BRANCH_CASHIER,
                UserRole.ROLE_WAREHOUSE_MANAGER,
                UserRole.ROLE_WAREHOUSE_STAFF
        );
    }

    private List<UserRole> getBranchEmployeeRoles() {

        return List.of(
                UserRole.ROLE_BRANCH_MANAGER,
                UserRole.ROLE_BRANCH_CASHIER,
                UserRole.ROLE_WAREHOUSE_MANAGER,
                UserRole.ROLE_WAREHOUSE_STAFF
        );
    }

    private boolean isBranchEmployeeRole(UserRole role) {

        return getBranchEmployeeRoles().contains(role);
    }

    // =========================================================
    // BRANCH MANAGER
    // =========================================================

    private void validateNoExistingBranchManager(Branch branch) {

        if (branch.getManager() != null) {
            throw new UserException(
                    "This branch already has a manager"
            );
        }
    }

    private void removeBranchManagerRelationship(User employee) {

        if (employee.getBranch() == null) {
            return;
        }

        Branch branch = employee.getBranch();

        if (branch.getManager() != null
                && branch.getManager().getId()
                .equals(employee.getId())) {

            branch.setManager(null);

            branchRepository.save(branch);
        }
    }

    // =========================================================
    // BRANCH VALIDATION
    // =========================================================

    private void validateBranchBelongsToStore(
            Branch branch,
            Store store) {

        if (branch.getStore() == null
                || !branch.getStore().getId().equals(store.getId())) {

            throw new UserException(
                    "Branch does not belong to this store"
            );
        }
    }

    // =========================================================
    // EMAIL
    // =========================================================

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new UserException("Email is required");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void checkEmailNotExists(String email) {

        if (userRepository.existsByEmail(email)) {
            throw new UserException(
                    "User with email already exists"
            );
        }
    }

    // =========================================================
    // FIND HELPERS
    // =========================================================

    private Store findStoreOrThrow(Long storeId) {

        if (storeId == null) {
            throw new UserException("Store id is required");
        }

        return storeRepository.findById(storeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Store not found with id: " + storeId
                        )
                );
    }

    private Branch findBranchOrThrow(Long branchId) {

        if (branchId == null) {
            throw new UserException("Branch id is required");
        }

        return branchRepository.findById(branchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Branch not found with id: " + branchId
                        )
                );
    }

    private User findEmployeeEntityOrThrow(Long employeeId) {

        if (employeeId == null) {
            throw new UserException("Employee id is required");
        }

        return userRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + employeeId
                        )
                );
    }
    private void initializeEmployeeStatus(User employee) {

        employee.setEmailVerified(false);

        employee.setApprovalStatus(
                EmployeeApprovalStatus.PENDING_VERIFICATION
        );

        employee.setAccountStatus(
                AccountStatus.PENDING_VERIFICATION
        );

        employee.setVerifiedBy(null);
        employee.setVerifiedAt(null);

        employee.setApprovedBy(null);
        employee.setApprovedAt(null);

        employee.setRejectedBy(null);
        employee.setRejectedAt(null);
        employee.setRejectionReason(null);
    }
}
