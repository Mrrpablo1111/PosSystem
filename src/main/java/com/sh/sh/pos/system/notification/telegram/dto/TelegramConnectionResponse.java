package com.sh.sh.pos.system.notification.telegram.dto;

public record TelegramConnectionResponse(
        String botLink,
        String expiresIn
) {
}
