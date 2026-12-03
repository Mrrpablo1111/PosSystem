CREATE TABLE notifications (
                               id BIGINT NOT NULL AUTO_INCREMENT,
                               user_id BIGINT NOT NULL,
                               type VARCHAR(50) NOT NULL,
                               title VARCHAR(150) NOT NULL,
                               message TEXT NOT NULL,
                               reference_type VARCHAR(50) NULL,
                               reference_id BIGINT NULL,
                               is_read TINYINT(1) NOT NULL DEFAULT 0,
                               created_at DATETIME(6) NOT NULL,

                               PRIMARY KEY (id),

                               INDEX idx_notification_user_created (user_id, created_at),
                               INDEX idx_notification_user_read (user_id, is_read),

                               CONSTRAINT fk_notification_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(id)
) ENGINE=InnoDB;