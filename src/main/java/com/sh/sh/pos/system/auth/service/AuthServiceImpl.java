
package com.sh.sh.pos.system.auth.service;

import com.sh.sh.pos.system.auth.dto.RegisterRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.sh.sh.pos.system.auth.dto.AuthResponse;
import com.sh.sh.pos.system.auth.dto.LoginDto;
import com.sh.sh.pos.system.user.dto.UserDTO;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthRegistrationService registrationService;
    private final AccountVerificationService verificationService;
    private final AuthSessionService sessionService;
    private final PasswordRecoveryService passwordRecoveryService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        return registrationService.register(request);
    }

    @Override
    public void verifyAccount(String identifier, String otp) {
        verificationService.verifyAccount(identifier, otp);
    }

    @Override
    public void resendVerificationOtp(String identifier) {
        verificationService.resendVerificationOtp(identifier);
    }

    @Override
    public AuthResponse login(LoginDto dto) {
        return sessionService.login(dto);
    }

    @Override
    public AuthResponse refreshToken(
            String refreshToken,
            String deviceId) {

        return sessionService.refreshToken(
                refreshToken,
                deviceId
        );
    }

    @Override
    public void logout(
            String token,
            String email,
            String deviceId) {

        sessionService.logout(token, email, deviceId);
    }

    @Override
    public UserDTO getCurrentUser(Authentication authentication) {
        return sessionService.getCurrentUser(authentication);
    }

    @Override
    public void createPasswordResetOtp(String identifier)
            throws MessagingException {

        passwordRecoveryService.createPasswordResetOtp(identifier);
    }

    @Override
    public String verifyPasswordResetOtp(
            String identifier,
            String otp) {

        return passwordRecoveryService.verifyPasswordResetOtp(
                identifier,
                otp
        );
    }

    @Override
    public void resetPassword(
            String token,
            String newPassword) {

        passwordRecoveryService.resetPassword(
                token,
                newPassword
        );
    }
}
