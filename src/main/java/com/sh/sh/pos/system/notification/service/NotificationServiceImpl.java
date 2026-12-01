package com.sh.sh.pos.system.notification.service;

import com.sh.sh.pos.system.enums.NotificationType;
import com.sh.sh.pos.system.notification.dto.NotificationDTO;
import com.sh.sh.pos.system.notification.model.Notification;
import com.sh.sh.pos.system.notification.repository.NotificationRepository;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public NotificationDTO createNotification(Long recipientUserId,
                                              NotificationType type,
                                              String title,
                                              String message,
                                              String referenceType,
                                              Long referenceId) {
        User user = userRepository.findById(recipientUserId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "User not found: " + recipientUserId
                        )
                );
        Notification notification = new Notification();

        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);

        Notification saved = notificationRepository.save(notification);
        return toDTO(saved);
    }

    @Override
    public List<NotificationDTO> getMyNotifications(Long userId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(
                        userId,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.DESC, "createdAt")
                        )
                )
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public NotificationDTO markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, userId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Notification not found"
                        )
                );

        notification.setRead(true);

        return toDTO(notificationRepository.save(notification));
    }

    @Override
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllAsRead(userId);
    }

    @Override
    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }
    private NotificationDTO toDTO(Notification notification) {
        return NotificationDTO.builder()
                .id(notification.getId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .referenceType(notification.getReferenceType())
                .referenceId(notification.getReferenceId())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
