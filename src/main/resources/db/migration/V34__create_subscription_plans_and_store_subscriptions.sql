
CREATE TABLE subscription_plans (
                                    id BIGINT NOT NULL AUTO_INCREMENT,
                                    name VARCHAR(100) NOT NULL,
                                    code VARCHAR(50) NOT NULL,
                                    description VARCHAR(500),

                                    price DECIMAL(19,4) NOT NULL DEFAULT 0.0000,
                                    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
                                    billing_cycle VARCHAR(20) NOT NULL DEFAULT 'MONTHLY',

                                    max_branches INT NULL,
                                    max_staff INT NULL,
                                    max_products INT NULL,
                                    max_warehouses INT NULL,
                                    max_monthly_transactions INT NULL,

                                    trial_days INT NOT NULL DEFAULT 0,
                                    is_active BOOLEAN NOT NULL DEFAULT TRUE,

                                    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                                    PRIMARY KEY (id),

                                    CONSTRAINT uk_subscription_plans_code
                                        UNIQUE (code),

                                    CONSTRAINT chk_subscription_plan_price
                                        CHECK (price >= 0),

                                    CONSTRAINT chk_subscription_plan_trial_days
                                        CHECK (trial_days >= 0),

                                    CONSTRAINT chk_subscription_plan_limits
                                        CHECK (
                                            (max_branches IS NULL OR max_branches >= 0)
                                                AND (max_staff IS NULL OR max_staff >= 0)
                                                AND (max_products IS NULL OR max_products >= 0)
                                                AND (max_warehouses IS NULL OR max_warehouses >= 0)
                                                AND (
                                                max_monthly_transactions IS NULL
                                                    OR max_monthly_transactions >= 0
                                                )
                                            )
) ENGINE=InnoDB;


CREATE TABLE store_subscriptions (
                                     id BIGINT NOT NULL AUTO_INCREMENT,

                                     store_id BIGINT NOT NULL,
                                     subscription_plan_id BIGINT NOT NULL,

                                     status VARCHAR(30) NOT NULL DEFAULT 'PENDING_PAYMENT',

                                     start_date DATETIME(6) NULL,
                                     end_date DATETIME(6) NULL,
                                     trial_end_date DATETIME(6) NULL,

                                     max_branches INT NULL,
                                     max_staff INT NULL,
                                     max_products INT NULL,
                                     max_warehouses INT NULL,
                                     max_monthly_transactions INT NULL,

                                     created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                     updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                                     PRIMARY KEY (id),

                                     INDEX idx_store_subscription_store_status (store_id, status),
                                     INDEX idx_store_subscription_store_created (store_id, created_at),
                                     INDEX idx_store_subscription_plan (subscription_plan_id),

                                     CONSTRAINT fk_store_subscription_store
                                         FOREIGN KEY (store_id) REFERENCES stores(id)
                                             ON DELETE RESTRICT ON UPDATE CASCADE,

                                     CONSTRAINT fk_store_subscription_plan
                                         FOREIGN KEY (subscription_plan_id) REFERENCES subscription_plans(id)
                                             ON DELETE RESTRICT ON UPDATE CASCADE,

                                     CONSTRAINT chk_store_subscription_limits
                                         CHECK (
                                             (max_branches IS NULL OR max_branches >= 0)
                                                 AND (max_staff IS NULL OR max_staff >= 0)
                                                 AND (max_products IS NULL OR max_products >= 0)
                                                 AND (max_warehouses IS NULL OR max_warehouses >= 0)
                                                 AND (
                                                 max_monthly_transactions IS NULL
                                                     OR max_monthly_transactions >= 0
                                                 )
                                             )
) ENGINE=InnoDB;
