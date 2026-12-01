package com.sh.sh.pos.system.notification.service;

import com.sh.sh.pos.system.enums.NotificationType;
import com.sh.sh.pos.system.notification.dto.NotificationDTO;

import java.util.List;

public interface NotificationService {

    NotificationDTO createNotification(
            Long recipientUserId,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId
    );

    List<NotificationDTO> getMyNotifications(
            Long userId,
            int page,
            int size
    );

    NotificationDTO markAsRead(
            Long notificationId,
            Long userId
    );

    int markAllAsRead(Long userId);

    long countUnread(Long userId);
}
