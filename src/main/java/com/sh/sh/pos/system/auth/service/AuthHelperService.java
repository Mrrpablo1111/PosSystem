
package com.sh.sh.pos.system.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class AuthHelperService {

    private static final String DEFAULT_DEVICE_ID = "WEB";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String generateOtp() {
        return String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );
    }

    public boolean otpMatches(String storedOtp, String submittedOtp) {
        if (storedOtp == null || submittedOtp == null) {
            return false;
        }

        return MessageDigest.isEqual(
                storedOtp.getBytes(StandardCharsets.UTF_8),
                submittedOtp.trim().getBytes(StandardCharsets.UTF_8)
        );
    }

    public String normalizeFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return null;
        }

        return fullName.trim().replaceAll("\\s+", " ");
    }

    public String normalizeIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        String value = identifier.trim();

        if (value.contains("@")) {
            return normalizeEmail(value);
        }

        return normalizePhone(value);
    }

    public String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    public String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }

        String value = phone.trim()
                .replaceAll("\\s+", "")
                .replace("-", "")
                .replace("(", "")
                .replace(")", "");

        // Cambodia local format: 012345678 -> +85512345678
        if (value.startsWith("0")) {
            value = "+855" + value.substring(1);
        }
        // International format: 85512345678 -> +85512345678
        else if (value.startsWith("855")) {
            value = "+" + value;
        }

        return value;
    }

    public String normalizeDeviceId(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            return DEFAULT_DEVICE_ID;
        }

        return deviceId.trim()
                .replaceAll("\\s+", "_")
                .toUpperCase(Locale.ROOT);
    }
}
