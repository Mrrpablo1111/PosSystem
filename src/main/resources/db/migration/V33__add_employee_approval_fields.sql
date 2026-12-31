-- Add employee approval workflow fields

ALTER TABLE users
    ADD COLUMN approval_status VARCHAR(30)
        NOT NULL DEFAULT 'PENDING_VERIFICATION',

    ADD COLUMN approved_by BIGINT NULL,

    ADD COLUMN approved_at DATETIME(6) NULL,

    ADD COLUMN rejected_by BIGINT NULL,

    ADD COLUMN rejected_at DATETIME(6) NULL,

    ADD COLUMN rejection_reason VARCHAR(500) NULL;

-- Foreign key for the admin who approved the employee
ALTER TABLE users
    ADD CONSTRAINT fk_users_approved_by
        FOREIGN KEY (approved_by)
            REFERENCES users(id);

-- Foreign key for the admin who rejected the employee
ALTER TABLE users
    ADD CONSTRAINT fk_users_rejected_by
        FOREIGN KEY (rejected_by)
            REFERENCES users(id);

-- Index for filtering employees by approval status
CREATE INDEX idx_users_store_approval_status
    ON users (store_id, approval_status);