package com.sh.sh.pos.system.notification.telegram.service;

import com.sh.sh.pos.system.notification.telegram.model.TelegramConnection;
import com.sh.sh.pos.system.notification.telegram.repository.TelegramConnectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collection;


@Service
public class TelegramNotificationService {
    private static final Logger log =
            LoggerFactory.getLogger(TelegramNotificationService.class);

    private final TelegramConnectionRepository connectionRepository;
    private final TelegramBotClient telegramBotClient;

    public TelegramNotificationService(
            TelegramConnectionRepository connectionRepository,
            TelegramBotClient telegramBotClient
    ) {
        this.connectionRepository = connectionRepository;
        this.telegramBotClient = telegramBotClient;
    }

    /**
     * Sends a notification to one POS user.
     *
     * @return true if the message was sent successfully;
     *         false if the user is not connected or delivery failed.
     */
    public boolean sendNotification(
            Long recipientUserId,
            String title,
            String message
    ) {
        if (recipientUserId == null) {
            log.warn("Cannot send Telegram notification: recipient user ID is null.");
            return false;
        }

        if (!StringUtils.hasText(title) || !StringUtils.hasText(message)) {
            log.warn(
                    "Cannot send Telegram notification to user {}: title or message is empty.",
                    recipientUserId
            );
            return false;
        }

        TelegramConnection connection = connectionRepository
                .findByUserId(recipientUserId)
                .orElse(null);

        if (connection == null || !connection.isActive()) {
            log.debug(
                    "Telegram notification skipped: user {} has no active Telegram connection.",
                    recipientUserId
            );
            return false;
        }

        if (!StringUtils.hasText(connection.getChatId())) {
            log.warn(
                    "Telegram notification skipped: user {} has an invalid chat ID.",
                    recipientUserId
            );
            return false;
        }

        String text = formatMessage(title, message);

        try {
            telegramBotClient.sendMessage(connection.getChatId(), text);

            log.debug(
                    "Telegram notification sent successfully to POS user {}.",
                    recipientUserId
            );

            return true;

        } catch (Exception exception) {
            // Do not log the bot token, chat ID, or full notification content.
            log.error(
                    "Failed to send Telegram notification to POS user {}: {}",
                    recipientUserId,
                    exception.getMessage()
            );

            return false;
        }
    }

    /**
     * Sends the same notification to multiple POS users.
     *
     * Each recipient is handled independently so one failed delivery
     * does not prevent messages from reaching other recipients.
     */
    public int sendNotificationToUsers(
            Collection<Long> recipientUserIds,
            String title,
            String message
    ) {
        if (recipientUserIds == null || recipientUserIds.isEmpty()) {
            return 0;
        }

        int successfulDeliveries = 0;

        for (Long userId : recipientUserIds) {
            if (userId == null) {
                continue;
            }

            if (sendNotification(userId, title, message)) {
                successfulDeliveries++;
            }
        }

        return successfulDeliveries;
    }

    /**
     * Sends a direct response to a Telegram chat.
     *
     * This is used by the webhook when responding to /start.
     * Do not expose this method as a frontend API.
     */
    public void sendTextToChat(String chatId, String message) {
        if (!StringUtils.hasText(chatId) || !StringUtils.hasText(message)) {
            return;
        }
        try {
            telegramBotClient.sendMessage(chatId, message);
        } catch (Exception exception) {
            log.error(
                    "Failed to send Telegram response to chat: {}",
                    exception.getMessage()
            );
        }
    }

    private String formatMessage(String title, String message) {
        return """
                🔔 %s

                %s

                — SH-POS
                """.formatted(title.trim(), message.trim());
    }
}
