ALTER TABLE users
    ADD COLUMN account_status VARCHAR(30) NULL,
ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE,
ADD COLUMN verified_by BIGINT NULL,
ADD COLUMN verified_at DATETIME NULL;

UPDATE users
SET account_status = CASE
                         WHEN verified = TRUE THEN 'ACTIVE'
                         ELSE 'PENDING_VERIFICATION'
    END;

ALTER TABLE users
    MODIFY COLUMN account_status VARCHAR(30) NOT NULL;

ALTER TABLE users
    ADD CONSTRAINT fk_users_verified_by
        FOREIGN KEY (verified_by) REFERENCES users(id);