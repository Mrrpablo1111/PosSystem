package com.sh.sh.pos.system.notification.telegram.repository;

import com.sh.sh.pos.system.notification.telegram.model.TelegramConnectionToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TelegramConnectionTokenRepository extends JpaRepository<TelegramConnectionToken, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t
        FROM TelegramConnectionToken t
        WHERE t.tokenHash = :tokenHash
        AND t.usedAt IS NULL
    """)
    Optional<TelegramConnectionToken> findUnusedTokenForUpdate(
            @Param("tokenHash") String tokenHash
    );
}
