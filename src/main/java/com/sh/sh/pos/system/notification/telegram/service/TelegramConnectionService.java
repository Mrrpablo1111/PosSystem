package com.sh.sh.pos.system.notification.telegram.service;

import com.sh.sh.pos.system.notification.telegram.config.TelegramProperties;
import com.sh.sh.pos.system.notification.telegram.dto.TelegramConnectionResponse;
import com.sh.sh.pos.system.notification.telegram.model.TelegramConnection;
import com.sh.sh.pos.system.notification.telegram.model.TelegramConnectionToken;
import com.sh.sh.pos.system.notification.telegram.repository.TelegramConnectionRepository;
import com.sh.sh.pos.system.notification.telegram.repository.TelegramConnectionTokenRepository;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TelegramConnectionService {
    private static final int TOKEN_BYTES = 32;
    private static final int TOKEN_EXPIRY_MINUTES = 5;

    private final SecureRandom secureRandom = new SecureRandom();

    private final UserRepository userRepository;
    private final TelegramConnectionRepository connectionRepository;
    private final TelegramConnectionTokenRepository tokenRepository;
    private final TelegramProperties telegramProperties;

    @Transactional
    public TelegramConnectionResponse createConnectionLink(
            Long authenticatedUserId) {

        User user = userRepository.findById(authenticatedUserId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found")
                );

        // Invalidate previous unused tokens for this user.
        // Existing tokens are also protected by their short expiry.
        LocalDateTime now = LocalDateTime.now();

        String rawToken = generateToken();

        TelegramConnectionToken token = new TelegramConnectionToken();
        token.setUser(user);
        token.setTokenHash(hashToken(rawToken));
        token.setExpiresAt(now.plusMinutes(TOKEN_EXPIRY_MINUTES));

        tokenRepository.save(token);

        String botUsername = telegramProperties.getBotUsername();

        if (botUsername == null || botUsername.isBlank()) {
            throw new IllegalStateException(
                    "Telegram bot username is not configured"
            );
        }

        String botLink = "https://t.me/"
                + botUsername.replaceFirst("^@", "")
                + "?start="
                + rawToken;

        return new TelegramConnectionResponse(
                botLink,
                TOKEN_EXPIRY_MINUTES + " minutes"
        );
    }

    @Transactional
    public void completeConnection(
            String rawToken,
            Long telegramUserId,
            String chatId,
            String telegramUsername) {

        if (rawToken == null || rawToken.isBlank()
                || telegramUserId == null
                || chatId == null || chatId.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid Telegram connection information"
            );
        }

        String tokenHash = hashToken(rawToken);

        TelegramConnectionToken token = tokenRepository
                .findUnusedTokenForUpdate(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid or already used Telegram connection token"
                        )
                );

        LocalDateTime now = LocalDateTime.now();

        if (token.getExpiresAt().isBefore(now)) {
            throw new IllegalArgumentException(
                    "Telegram connection token has expired"
            );
        }

        User user = token.getUser();

        // Do not allow one Telegram chat to connect to multiple POS users.
        connectionRepository.findByChatId(chatId)
                .filter(connection ->
                        !connection.getUser().getId().equals(user.getId())
                )
                .ifPresent(connection -> {
                    throw new IllegalStateException(
                            "This Telegram account is already connected"
                    );
                });

        TelegramConnection connection = connectionRepository
                .findByUserId(user.getId())
                .orElseGet(TelegramConnection::new);

        connection.setUser(user);
        connection.setTelegramUserId(telegramUserId);
        connection.setChatId(chatId);
        connection.setTelegramUsername(telegramUsername);
        connection.setActive(true);

        connectionRepository.save(connection);

        // A connection token can only be redeemed once.
        token.setUsedAt(now);
        tokenRepository.save(token);
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to hash Telegram connection token",
                    exception
            );
        }
    }
}
