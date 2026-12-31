
package com.sh.sh.pos.system.auth.service;

import java.util.UUID;

import jakarta.mail.MessagingException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.notification.email.service.EmailService;
import com.sh.sh.pos.system.notification.sms.SmsService;
import com.sh.sh.pos.system.service.redisservice.PasswordResetRedisService;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;
import com.sh.sh.pos.system.validator.PasswordValidator;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordRecoveryService {

    private static final String USER_NOT_FOUND = "User not found";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordValidator passwordValidator;
    private final PasswordResetRedisService passwordResetRedisService;
    private final EmailService emailService;
    private final SmsService smsService;
    private final AuthHelperService authHelperService;

    public void createPasswordResetOtp(String identifier) {

        String normalizedIdentifier =
                authHelperService.normalizeIdentifier(identifier);

        if (normalizedIdentifier == null) {
            throw new UserException(
                    "Email or phone number is required");
        }

        User user = findUserByIdentifier(normalizedIdentifier);

        String otp = authHelperService.generateOtp();

        passwordResetRedisService.saveOtp(
                normalizedIdentifier,
                otp
        );

        try {

            if (normalizedIdentifier.contains("@")) {

                emailService.sendPasswordResetOtpEmail(
                        user.getEmail(),
                        user.getFullName(),
                        otp
                );

                log.info(
                        "Password reset OTP delivery requested by email. userId={}",
                        user.getId()
                );

            } else {

                smsService.sendOtp(user.getPhone(), otp);

                log.info(
                        "Password reset OTP delivery requested by SMS. userId={}",
                        user.getId()
                );
            }

        } catch (RuntimeException e) {

            passwordResetRedisService.deleteOtp(
                    normalizedIdentifier
            );

            log.error(
                    "Password reset OTP delivery failed. userId={}",
                    user.getId(),
                    e
            );

            throw new UserException(
                    "Unable to send password reset OTP. Please try again."
            );
        }
    }

    public String verifyPasswordResetOtp(
            String identifier,
            String otp) {

        String normalizedIdentifier =
                authHelperService.normalizeIdentifier(identifier);

        if (normalizedIdentifier == null) {
            throw new UserException(
                    "Email or phone number is required");
        }

        if (otp == null || otp.isBlank()) {
            throw new UserException("OTP is required");
        }

        String cleanOtp = otp.trim();

        if (!cleanOtp.matches("^\\d{6}$")) {
            throw new UserException(
                    "OTP must contain exactly 6 digits");
        }

        if (passwordResetRedisService.hasExceededOtpAttempts(
                normalizedIdentifier)) {

            throw new UserException(
                    "Too many invalid OTP attempts. Please request a new OTP.");
        }

        String storedOtp =
                passwordResetRedisService.getOtp(normalizedIdentifier);

        if (storedOtp == null) {
            throw new UserException("OTP is invalid or expired");
        }

        if (!authHelperService.otpMatches(storedOtp, cleanOtp)) {

            long attempts =
                    passwordResetRedisService.incrementOtpAttempts(
                            normalizedIdentifier
                    );

            log.warn(
                    "Invalid password reset OTP. Attempts={}",
                    attempts
            );

            throw new UserException("Invalid OTP");
        }

        User user = findUserByIdentifier(normalizedIdentifier);

        String resetToken = UUID.randomUUID().toString();

        passwordResetRedisService.saveResetToken(
                resetToken,
                user.getEmail()
        );

        passwordResetRedisService.deleteOtp(
                normalizedIdentifier
        );

        log.info(
                "Password reset OTP verified successfully. userId={}",
                user.getId()
        );

        return resetToken;
    }

    @Transactional
    public void resetPassword(
            String resetToken,
            String newPassword) {

        if (resetToken == null || resetToken.isBlank()) {
            throw new UserException("Reset token is required");
        }

        passwordValidator.validate(newPassword);

        String cleanResetToken = resetToken.trim();

        String email =
                passwordResetRedisService.getEmailFromResetToken(
                        cleanResetToken
                );

        if (email == null || email.isBlank()) {
            throw new UserException(
                    "Invalid or expired reset token");
        }

        email = authHelperService.normalizeEmail(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserException(USER_NOT_FOUND));

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        passwordResetRedisService.deleteResetToken(cleanResetToken);

        log.info(
                "Password reset successful. userId={}",
                user.getId()
        );
    }

    private User findUserByIdentifier(String identifier) {

        if (identifier == null || identifier.isBlank()) {
            throw new UserException(
                    "Email or phone number is required");
        }

        if (identifier.contains("@")) {

            String email =
                    authHelperService.normalizeEmail(identifier);

            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new UserException(USER_NOT_FOUND));
        }

        String phone =
                authHelperService.normalizePhone(identifier);

        return userRepository.findByPhone(phone)
                .orElseThrow(() -> new UserException(USER_NOT_FOUND));
    }
}
