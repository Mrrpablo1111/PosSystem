package com.sh.sh.pos.system.notification.telegram.repository;

import com.sh.sh.pos.system.notification.telegram.model.TelegramConnection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramConnectionRepository  extends JpaRepository<TelegramConnection, Long> {
    Optional<TelegramConnection> findByUserId(Long userId);

    Optional<TelegramConnection> findByChatId(String chatId);

    boolean existsByChatId(String chatId);
}
