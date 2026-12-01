package com.sh.sh.pos.system.notification.telegram.controller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.sh.sh.pos.system.notification.telegram.config.TelegramProperties;
import com.sh.sh.pos.system.notification.telegram.service.TelegramConnectionService;
import com.sh.sh.pos.system.notification.telegram.service.TelegramNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@RestController
@RequestMapping("/api/webhooks/telegram")
public class TelegramWebhookController {
    private static final Logger log =
            LoggerFactory.getLogger(TelegramWebhookController.class);

    /*
     * Telegram deep-link start parameters:
     * - 1 to 64 characters
     * - letters, digits, underscore and hyphen
     *
     * The generated Base64 URL-safe token should match this pattern.
     */
    private static final Pattern START_COMMAND_PATTERN =
            Pattern.compile("^/start(?:@\\w+)?(?:\\s+([A-Za-z0-9_-]{1,64}))?$");

    private static final String TELEGRAM_SECRET_HEADER =
            "X-Telegram-Bot-Api-Secret-Token";

    private final TelegramProperties telegramProperties;
    private final TelegramConnectionService telegramConnectionService;
    private final TelegramNotificationService telegramNotificationService;

    public TelegramWebhookController(
            TelegramProperties telegramProperties,
            TelegramConnectionService telegramConnectionService,
            TelegramNotificationService telegramNotificationService
    ) {
        this.telegramProperties = telegramProperties;
        this.telegramConnectionService = telegramConnectionService;
        this.telegramNotificationService = telegramNotificationService;
    }

    /**
     * Telegram sends updates to this endpoint.
     *
     * Configure this URL using Telegram's setWebhook method:
     * https://your-domain.com/api/webhooks/telegram
     */
    @PostMapping
    public ResponseEntity<Void> receiveUpdate(
            @RequestHeader(
                    name = TELEGRAM_SECRET_HEADER,
                    required = false
            ) String suppliedSecret,
            @RequestBody TelegramUpdate update
    ) {
        if (!isValidWebhookSecret(suppliedSecret)) {
            log.warn("Rejected Telegram webhook request with invalid secret.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (update == null || update.message() == null) {
            // We currently only handle regular messages.
            return ResponseEntity.ok().build();
        }

        TelegramMessage message = update.message();

        if (message.chat() == null
                || message.from() == null
                || !StringUtils.hasText(message.text())) {
            return ResponseEntity.ok().build();
        }

        // Account linking must happen through a private conversation.
        if (!"private".equalsIgnoreCase(message.chat().type())) {
            return ResponseEntity.ok().build();
        }

        handleMessage(message);

        return ResponseEntity.ok().build();
    }

    private void handleMessage(TelegramMessage message) {
        String text = message.text().trim();

        Matcher matcher = START_COMMAND_PATTERN.matcher(text);

        if (!matcher.matches()) {
            return;
        }

        String token = matcher.group(1);

        String chatId = String.valueOf(message.chat().id());
        Long telegramUserId = message.from().id();
        String telegramUsername = message.from().username();

        if (telegramUserId == null || !StringUtils.hasText(chatId)) {
            log.warn("Received Telegram /start message without valid user or chat information.");
            return;
        }

        if (!StringUtils.hasText(token)) {
            telegramNotificationService.sendTextToChat(
                    chatId,
                    """
                    👋 Welcome to SH-POS!

                    To connect your Telegram account:

                    1. Sign in to your SH-POS account.
                    2. Open Settings → Notifications.
                    3. Select Connect Telegram.
                    4. Open the connection link provided by SH-POS.

                    Your Telegram account will be connected securely.
                    """
            );
            return;
        }

        try {
            telegramConnectionService.completeConnection(
                    token,
                    telegramUserId,
                    chatId,
                    telegramUsername
            );

            telegramNotificationService.sendTextToChat(
                    chatId,
                    """
                    ✅ Your Telegram account is now connected to SH-POS!

                    You can now receive notifications from your POS account.

                    To manage your notifications, open SH-POS → Settings → Notifications.
                    """
            );

            log.info(
                    "Telegram account successfully connected for Telegram user {}.",
                    telegramUserId
            );

        } catch (IllegalArgumentException | IllegalStateException exception) {
            // Invalid, expired, already-used, or conflicting connection token.
            log.warn(
                    "Telegram account connection was rejected for Telegram user {}: {}",
                    telegramUserId,
                    exception.getMessage()
            );

            telegramNotificationService.sendTextToChat(
                    chatId,
                    """
                    ❌ We could not connect your Telegram account.

                    Your connection link may have expired or already been used.

                    Please return to SH-POS → Settings → Notifications
                    and generate a new connection link.
                    """
            );
        }
    }

    /**
     * Constant-time comparison helps prevent timing-based secret guessing.
     */
    private boolean isValidWebhookSecret(String suppliedSecret) {
        String expectedSecret = telegramProperties.getWebhookSecret();

        if (!StringUtils.hasText(expectedSecret)
                || !StringUtils.hasText(suppliedSecret)) {
            return false;
        }

        return MessageDigest.isEqual(
                expectedSecret.getBytes(StandardCharsets.UTF_8),
                suppliedSecret.getBytes(StandardCharsets.UTF_8)
        );
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TelegramUpdate(
            TelegramMessage message
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TelegramMessage(
            TelegramUser from,
            TelegramChat chat,
            String text
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TelegramUser(
            Long id,
            String username
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TelegramChat(
            Long id,
            String type
    ) {
    }
}
