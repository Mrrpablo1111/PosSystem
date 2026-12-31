
package com.sh.sh.pos.system.auth.service;

import com.sh.sh.pos.system.auth.dto.RegisterRequest;
import com.sh.sh.pos.system.domain.AccountStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.auth.dto.AuthResponse;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.notification.email.service.EmailService;
import com.sh.sh.pos.system.service.redisservice.AccountVerificationRedisService;
import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.user.mapper.UserMapper;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;
import com.sh.sh.pos.system.validator.PasswordValidator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthRegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordValidator passwordValidator;
    private final EmailService emailService;
    private final UserMapper userMapper;
    private final AccountVerificationRedisService accountVerificationRedisService;
    private final AuthHelperService authHelperService;

    private static final UserRole PUBLIC_REGISTRATION_ROLE =
            UserRole.ROLE_STORE_ADMIN;

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String fullName =
                authHelperService.normalizeFullName(request.getFullName());

        String email =
                authHelperService.normalizeEmail(request.getEmail());

        String phone =
                authHelperService.normalizePhone(request.getPhone());

        if (fullName == null || fullName.length() < 2) {
            throw new UserException(
                    "Full name must contain at least 2 characters");
        }

        if (email == null) {
            throw new UserException("Email is required");
        }

        if (request.getPassword() == null
                || request.getPassword().isBlank()) {
            throw new UserException("Password is required");
        }


        passwordValidator.validate(request.getPassword());

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new UserException("Phone number already registered");
        }

        if (userRepository.existsByEmail(email)) {
            throw new UserException("Email already registered");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Never accept a privileged role from public registration.
        user.setRole(PUBLIC_REGISTRATION_ROLE);
        user.setEmailVerified(false);
        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);

        User savedUser = userRepository.save(user);

        String otp = authHelperService.generateOtp();

        accountVerificationRedisService.saveOtp(email, otp);

        try {
            emailService.sendVerificationOtpEmail(
                    savedUser.getEmail(),
                    savedUser.getFullName(),
                    otp
            );

        } catch (RuntimeException e) {

            accountVerificationRedisService.deleteOtp(email);

            log.error(
                    "Failed to send verification email. userId={}",
                    savedUser.getId(),
                    e
            );

            throw new UserException(
                    "Unable to send verification email. Please try again.");
        }

        AuthResponse response = new AuthResponse();

        response.setUser(userMapper.toDTO(savedUser));
        response.setMessage(
                "User registered successfully. Please check your email for the verification code.");
        response.setTitle("Account verification required");

        return response;
    }
}
