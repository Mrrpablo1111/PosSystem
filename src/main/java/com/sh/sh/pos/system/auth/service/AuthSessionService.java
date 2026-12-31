
package com.sh.sh.pos.system.auth.service;

import java.time.LocalDateTime;

import com.sh.sh.pos.system.domain.AccountStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.auth.dto.AuthResponse;
import com.sh.sh.pos.system.auth.dto.LoginDto;
import com.sh.sh.pos.system.customer.service.CustomUserImpl;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.security.jwt.JwtProvider;
import com.sh.sh.pos.system.service.redisservice.JwtBlackListService;
import com.sh.sh.pos.system.service.redisservice.RefreshTokenRedisService;
import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.user.mapper.UserMapper;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthSessionService {

    private static final String USER_NOT_FOUND = "User not found";

    // Keep this value consistent with JwtProvider's refresh-token expiry.
    private static final long REFRESH_TOKEN_TTL_MS =
            7L * 24 * 60 * 60 * 1000;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final CustomUserImpl customUserImpl;
    private final RefreshTokenRedisService refreshTokenRedisService;
    private final JwtBlackListService jwtBlackListService;
    private final UserMapper userMapper;
    private final AuthHelperService authHelperService;

    @Transactional
    public AuthResponse login(LoginDto dto) {

        if (dto == null) {
            throw new UserException("Login data is required");
        }

        String identifier =
                authHelperService.normalizeIdentifier(dto.getIdentifier());

        if (identifier == null) {
            throw new UserException(
                    "Email or phone number is required");
        }

        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new UserException("Password is required");
        }

        String deviceId =
                authHelperService.normalizeDeviceId(dto.getDeviceId());

        User user = findUserByIdentifier(identifier);

        Authentication authentication =
                authenticate(identifier, dto.getPassword());

        validateAccountCanAuthenticate(user);

        String accessToken =
                jwtProvider.generateAccessToken(authentication);

        String refreshToken =
                jwtProvider.generateRefreshToken(authentication);

        refreshTokenRedisService.save(
                user.getEmail(),
                deviceId,
                refreshToken,
                REFRESH_TOKEN_TTL_MS
        );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        user.setLastLogin(LocalDateTime.now());

        userRepository.save(user);

        AuthResponse response = new AuthResponse();

        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setMessage("Welcome: " + user.getFullName());
        response.setUser(userMapper.toDTO(user));
        response.setTitle("Login success");

        log.info(
                "Login successful. userId={} device={}",
                user.getId(),
                deviceId
        );

        return response;
    }

    private Authentication authenticate(
            String identifier,
            String password) {

        UserDetails userDetails;

        try {

            userDetails =
                    customUserImpl.loadUserByUsername(identifier);

        } catch (Exception e) {

            log.warn(
                    "Authentication failed. reason={}",
                    e.getClass().getSimpleName()
            );

            throw new UserException("Invalid credentials");
        }

        if (userDetails == null
                || !passwordEncoder.matches(
                password,
                userDetails.getPassword())) {

            throw new UserException(
                    "Invalid email/phone number or password");
        }

        return createAuthentication(userDetails);
    }

    private Authentication createAuthentication(
            UserDetails userDetails) {

        if (userDetails == null) {
            throw new UserException("User details are required");
        }

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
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

    private void validateAccountCanAuthenticate(User user) {

        if (user == null) {
            throw new UserException(USER_NOT_FOUND);
        }

        if (!user.isEmailVerified()) {
            throw new UserException(
                    "Please verify your email before logging in");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UserException(
                    "Your account is not active. Please contact your administrator.");
        }
    }

    @Transactional
    public AuthResponse refreshToken(
            String refreshToken,
            String deviceId) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UserException("Refresh token required");
        }

        String normalizedToken = refreshToken.trim();

        if (normalizedToken.startsWith("Bearer ")) {
            normalizedToken = normalizedToken.substring(7).trim();
        }

        if (normalizedToken.isBlank()) {
            throw new UserException("Refresh token required");
        }

        String normalizedDeviceId =
                authHelperService.normalizeDeviceId(deviceId);

        if (!jwtProvider.validateRefreshToken(normalizedToken)) {
            throw new UserException(
                    "Invalid or expired refresh token");
        }

        Long userId;

        try {

            userId =
                    jwtProvider.getUserIdFromToken(normalizedToken);

        } catch (Exception e) {

            throw new UserException("Invalid refresh token");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserException(USER_NOT_FOUND));

        validateAccountCanAuthenticate(user);

        String email =
                authHelperService.normalizeEmail(user.getEmail());

        boolean valid = refreshTokenRedisService.isValid(
                email,
                normalizedDeviceId,
                normalizedToken
        );

        if (!valid) {
            throw new UserException(
                    "Session expired or logged out");
        }

        UserDetails userDetails =
                customUserImpl.loadUserByUsername(email);

        Authentication authentication =
                createAuthentication(userDetails);

        String newAccessToken =
                jwtProvider.generateAccessToken(authentication);

        String newRefreshToken =
                jwtProvider.generateRefreshToken(authentication);

        // Rotate the refresh token.
        refreshTokenRedisService.delete(
                email,
                normalizedDeviceId
        );

        refreshTokenRedisService.save(
                email,
                normalizedDeviceId,
                newRefreshToken,
                REFRESH_TOKEN_TTL_MS
        );

        AuthResponse response = new AuthResponse();

        response.setAccessToken(newAccessToken);
        response.setRefreshToken(newRefreshToken);
        response.setMessage("Token refreshed successfully");
        response.setUser(userMapper.toDTO(user));

        log.info(
                "Refresh successful. userId={} device={}",
                userId,
                normalizedDeviceId
        );

        return response;
    }

    public void logout(
            String token,
            String email,
            String deviceId) {

        if (token == null || token.isBlank()) {
            throw new UserException("Access token is required");
        }

        String rawToken = token.trim();

        if (rawToken.startsWith("Bearer ")) {
            rawToken = rawToken.substring(7).trim();
        }

        String actualDeviceId =
                authHelperService.normalizeDeviceId(deviceId);

        if (!jwtProvider.validateAccessToken(rawToken)) {
            throw new UserException(
                    "Invalid or expired access token");
        }

        Long userId;

        try {

            userId = jwtProvider.getUserIdFromToken(rawToken);

        } catch (Exception e) {

            throw new UserException("Invalid access token");
        }

        String tokenEmail =
                jwtProvider.getEmailFromToken(rawToken);

        if (tokenEmail == null || tokenEmail.isBlank()) {
            throw new UserException("Invalid access token");
        }

        tokenEmail =
                authHelperService.normalizeEmail(tokenEmail);

        long remainingTime =
                jwtProvider.getRemainingExpiration(rawToken);

        if (remainingTime > 0) {
            jwtBlackListService.blacklistToken(
                    rawToken,
                    remainingTime
            );
        }

        refreshTokenRedisService.delete(
                tokenEmail,
                actualDeviceId
        );

        SecurityContextHolder.clearContext();

        log.info(
                "User logged out. userId={} device={}",
                userId,
                actualDeviceId
        );
    }

    public UserDTO getCurrentUser(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new UserException("Authentication required");
        }

        String principalName = authentication.getName();

        if (principalName == null || principalName.isBlank()) {
            throw new UserException(
                    "Authenticated user ID is missing");
        }

        long userId;

        try {

            userId = Long.parseLong(principalName);

        } catch (NumberFormatException e) {

            throw new UserException(
                    "Authenticated user ID is invalid");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserException(USER_NOT_FOUND));

        return userMapper.toDTO(user);
    }
}
