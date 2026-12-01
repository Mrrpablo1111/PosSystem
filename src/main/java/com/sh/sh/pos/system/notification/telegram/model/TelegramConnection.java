package com.sh.sh.pos.system.notification.telegram.model;

import com.sh.sh.pos.system.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "telegram_connections",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_telegram_connection_user",
                        columnNames = "user_id"
                ),
                @UniqueConstraint(
                        name = "uk_telegram_connection_chat",
                        columnNames = "chat_id"
                )
        }
)
@Getter
@Setter
public class TelegramConnection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "telegram_user_id", nullable = false)
    private Long telegramUserId;

    @Column(name = "chat_id", nullable = false, length = 100)
    private String chatId;

    @Column(name = "telegram_username", length = 100)
    private String telegramUsername;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "connected_at", nullable = false)
    private LocalDateTime connectedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        connectedAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
