-- =========================================
-- Telegram Connections
-- =========================================

CREATE TABLE telegram_connections (
                                      id BIGINT NOT NULL AUTO_INCREMENT,

                                      user_id BIGINT NOT NULL,
                                      telegram_user_id BIGINT NOT NULL,

                                      chat_id VARCHAR(100) NOT NULL,
                                      telegram_username VARCHAR(100) NULL,

                                      active BIT(1) NOT NULL,

                                      connected_at DATETIME(6) NOT NULL,
                                      updated_at DATETIME(6) NOT NULL,

                                      PRIMARY KEY (id),

                                      CONSTRAINT uk_telegram_connection_user
                                          UNIQUE (user_id),

                                      CONSTRAINT uk_telegram_connection_chat
                                          UNIQUE (chat_id),

                                      CONSTRAINT fk_telegram_connection_user
                                          FOREIGN KEY (user_id)
                                              REFERENCES users(id)
) ENGINE=InnoDB;


-- =========================================
-- Telegram Connection Tokens
-- =========================================

CREATE TABLE telegram_connection_tokens (
                                            id BIGINT NOT NULL AUTO_INCREMENT,

                                            user_id BIGINT NOT NULL,

                                            token_hash VARCHAR(64) NOT NULL,

                                            expires_at DATETIME(6) NOT NULL,
                                            used_at DATETIME(6) NULL,
                                            created_at DATETIME(6) NOT NULL,

                                            PRIMARY KEY (id),

                                            CONSTRAINT fk_telegram_token_user
                                                FOREIGN KEY (user_id)
                                                    REFERENCES users(id),

                                            UNIQUE INDEX idx_telegram_token_hash (token_hash)
) ENGINE=InnoDB;