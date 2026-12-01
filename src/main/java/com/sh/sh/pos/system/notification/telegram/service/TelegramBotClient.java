package com.sh.sh.pos.system.notification.telegram.service;

import com.sh.sh.pos.system.notification.telegram.config.TelegramProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Component
@Slf4j
public class TelegramBotClient {
    private final RestClient restClient;
    private final TelegramProperties properties;

    public TelegramBotClient(
            RestClient.Builder restClientBuilder,
            TelegramProperties properties) {

        this.properties = properties;

        this.restClient = restClientBuilder
                .baseUrl(properties.getApiBaseUrl())
                .build();
    }
    public void sendMessage(String chatId, String message) {

        if (chatId == null || chatId.isBlank()) {
            throw new IllegalArgumentException("Telegram chat ID is required");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Telegram message is required");
        }

        if (message.length() > 4096) {
            throw new IllegalArgumentException(
                    "Telegram message cannot exceed 4096 characters"
            );
        }

        Map<String, Object> request = Map.of(
                "chat_id", chatId,
                "text", message
        );

        execute("sendMessage", request);

        log.debug("Telegram message sent successfully to chat {}", chatId);
    }

    public void setWebhook() {

        String webhookUrl = properties.getWebhookUrl();
        String webhookSecret = properties.getWebhookSecret();

        if (webhookUrl == null || webhookUrl.isBlank()) {
            throw new IllegalStateException(
                    "Telegram webhook URL is not configured"
            );
        }

        if (webhookSecret == null
                || !webhookSecret.matches("[A-Za-z0-9_-]{1,256}")) {
            throw new IllegalStateException(
                    "A valid Telegram webhook secret is required"
            );
        }

        Map<String, Object> request = Map.of(
                "url", webhookUrl,
                "secret_token", webhookSecret,
                "allowed_updates", new String[]{"message"}
        );

        execute("setWebhook", request);

        log.info("Telegram webhook registered successfully");
    }

    private void execute(
            String method,
            Map<String, Object> request) {

        String botToken = properties.getBotToken();

        if (botToken == null || botToken.isBlank()) {
            throw new IllegalStateException(
                    "Telegram bot token is not configured"
            );
        }

        try {
            Map<?, ?> response = restClient.post()
                    .uri("/bot{token}/{method}", botToken, method)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            if (response == null
                    || !Boolean.TRUE.equals(response.get("ok"))) {

                throw new IllegalStateException(
                        "Telegram API rejected method: " + method
                );
            }

        } catch (RestClientException exception) {
            log.error(
                    "Telegram API request failed for method {}",
                    method
            );

            throw new IllegalStateException(
                    "Unable to communicate with Telegram",
                    exception
            );
        }
    }
}
