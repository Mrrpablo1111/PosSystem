ALTER TABLE products
    ADD COLUMN deactivated_at DATETIME(6) NULL,
    ADD COLUMN deactivated_by BIGINT NULL;

ALTER TABLE products
    ADD CONSTRAINT fk_products_deactivated_by
        FOREIGN KEY (deactivated_by)
            REFERENCES users(id);