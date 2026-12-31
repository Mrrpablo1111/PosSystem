package com.sh.sh.pos.system.auth.service;

import com.sh.sh.pos.system.auth.dto.RegisterRequest;
import org.springframework.security.core.Authentication;

import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.auth.dto.LoginDto;
import com.sh.sh.pos.system.auth.dto.AuthResponse;

import jakarta.mail.MessagingException;

public interface AuthService {

	AuthResponse register(RegisterRequest request);

	AuthResponse login(LoginDto dto);

	void resetPassword(String token, String newPassword);

	void verifyAccount(String identifier, String otp);

	void resendVerificationOtp(String identifier);

	AuthResponse refreshToken(String refreshToken, String deviceId);

	void logout(String token, String email, String deviceId);

	void createPasswordResetOtp(String identifier)
			throws MessagingException;

	String verifyPasswordResetOtp(String identifier, String otp);

	UserDTO getCurrentUser(Authentication authentication);
}