package com.sh.sh.pos.system.notification.dto;

import com.sh.sh.pos.system.enums.NotificationType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationDTO {
    private Long id;

    private NotificationType type;

    private String title;

    private String message;

    private String referenceType;

    private Long referenceId;

    private boolean read;

    private LocalDateTime createdAt;
}
