
package com.sh.sh.pos.system.auth.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.domain.EmployeeApprovalStatus;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.notification.email.service.EmailService;
import com.sh.sh.pos.system.service.redisservice.AccountVerificationRedisService;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountVerificationService {

    private static final String USER_NOT_FOUND = "User not found";

    private static final List<UserRole> EMPLOYEE_ROLES = List.of(
            UserRole.ROLE_STORE_MANAGER,
            UserRole.ROLE_BRANCH_MANAGER,
            UserRole.ROLE_BRANCH_CASHIER,
            UserRole.ROLE_WAREHOUSE_MANAGER,
            UserRole.ROLE_WAREHOUSE_STAFF
    );

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final AccountVerificationRedisService accountVerificationRedisService;
    private final AuthHelperService authHelperService;

    /**
     * Verify account using email OTP.
     */
    public void verifyAccount(String identifier, String otp) {

        String email = authHelperService.normalizeEmail(identifier);

        if (email == null) {
            throw new UserException("Valid email is required");
        }

        if (otp == null || !otp.trim().matches("^\\d{6}$")) {
            throw new UserException("OTP must contain exactly 6 digits");
        }

        String submittedOtp = otp.trim();

        if (accountVerificationRedisService.hasExceededOtpAttempts(email)) {
            throw new UserException(
                    "Too many invalid OTP attempts. Please request a new OTP."
            );
        }

        String storedOtp = accountVerificationRedisService.getOtp(email);

        if (storedOtp == null) {
            throw new UserException("OTP is invalid or expired");
        }

        if (!authHelperService.otpMatches(storedOtp, submittedOtp)) {

            accountVerificationRedisService.incrementOtpAttempts(email);

            throw new UserException("Invalid OTP");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserException(USER_NOT_FOUND));

        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            user.setVerifiedAt(LocalDateTime.now());
        }

        updateAccountStatusAfterEmailVerification(user);

        userRepository.save(user);

        // OTP is single-use.
        accountVerificationRedisService.deleteOtp(email);

        log.info(
                "Email verification processed successfully. userId={}, role={}, accountStatus={}, approvalStatus={}",
                user.getId(),
                user.getRole(),
                user.getAccountStatus(),
                user.getApprovalStatus()
        );
    }

    private void updateAccountStatusAfterEmailVerification(User user) {

        UserRole role = user.getRole();

        if (role == null) {
            throw new UserException("User role is not configured");
        }

        // Employee workflow.
        if (EMPLOYEE_ROLES.contains(role)) {

            if (user.getApprovalStatus()
                    == EmployeeApprovalStatus.PENDING_VERIFICATION) {

                user.setApprovalStatus(
                        EmployeeApprovalStatus.PENDING_APPROVAL
                );

                user.setAccountStatus(
                        AccountStatus.PENDING_APPROVAL
                );
            }

            return;
        }

        // Store Admin workflow.
        if (role == UserRole.ROLE_STORE_ADMIN) {

            if (user.getAccountStatus()
                    == AccountStatus.PENDING_VERIFICATION) {

                user.setApprovalStatus(
                        EmployeeApprovalStatus.NOT_REQUIRED
                );

                user.setAccountStatus(
                        AccountStatus.ACTIVE
                );
            }

            return;
        }}
    /**
     * Move verified employees to pending approval.
     *
     * Other account roles are not changed by employee approval workflow.
     */
    private void updateEmployeeApprovalStatus(User user) {

        if (user.getRole() == null
                || !EMPLOYEE_ROLES.contains(user.getRole())) {
            return;
        }

        if (user.getApprovalStatus()
                == EmployeeApprovalStatus.PENDING_VERIFICATION) {

            user.setApprovalStatus(
                    EmployeeApprovalStatus.PENDING_APPROVAL
            );

            user.setAccountStatus(
                    AccountStatus.PENDING_APPROVAL
            );
        }
    }

    /**
     * Resend email verification OTP.
     */
    public void resendVerificationOtp(String identifier) {

        String email = authHelperService.normalizeEmail(identifier);

        if (email == null) {
            throw new UserException("Valid email is required");
        }

        User user = userRepository.findByEmail(email).orElse(null);

        // Avoid exposing whether an account exists.
        if (user == null) {
            return;
        }

        if (user.isEmailVerified()) {
            throw new UserException("Email is already verified");
        }

        String otp = authHelperService.generateOtp();

        accountVerificationRedisService.saveOtp(email, otp);

        try {

            emailService.sendVerificationOtpEmail(
                    user.getEmail(),
                    user.getFullName(),
                    otp
            );

        } catch (RuntimeException e) {

            accountVerificationRedisService.deleteOtp(email);

            log.error(
                    "Failed to resend verification email. userId={}",
                    user.getId(),
                    e
            );

            throw new UserException(
                    "Unable to send verification email. Please try again."
            );
        }

        log.info(
                "Verification OTP resend requested. userId={}",
                user.getId()
        );
    }
}
