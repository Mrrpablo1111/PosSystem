package com.sh.sh.pos.system.notification.telegram.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.telegram")
public class TelegramProperties {
    private String botToken;
    private String botUsername;
    private String apiBaseUrl = "https://api.telegram.org";
    private String webhookUrl;
    private String webhookSecret;
}
