package com.sh.sh.pos.system.notification.email;

import com.sh.sh.pos.system.notification.email.dto.EmailDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailQueuePublisher {
    public static final String EMAIL_QUEUE = "email-queue";
    private final RedisTemplate<String, EmailDTO> redisTemplate;

    public EmailQueuePublisher(
            @Qualifier("emailRedisTemplate")
            RedisTemplate<String, EmailDTO> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    public void enqueue(EmailDTO email) {
        if (email == null) {
            throw new IllegalArgumentException("Email cannot be null");
        }

        if (email.getTo() == null || email.getTo().isBlank()) {
            throw new IllegalArgumentException("Email recipient is required");
        }

        // EmailWorker uses rightPop(), so leftPush() preserves FIFO order.
        redisTemplate.opsForList().leftPush(EMAIL_QUEUE, email);

        log.info(
                "Email queued successfully: to={}, storeId={}, subject={}",
                email.getTo(),
                email.getStoreId(),
                email.getSubject()
        );
    }
}
