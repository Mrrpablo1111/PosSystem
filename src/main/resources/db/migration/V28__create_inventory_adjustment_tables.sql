
-- =====================================================
-- Inventory Adjustment Header
-- =====================================================

CREATE TABLE inventory_adjustments (
                                       id BIGINT NOT NULL AUTO_INCREMENT,

                                       adjustment_number VARCHAR(60) NOT NULL,

                                       branch_id BIGINT NOT NULL,
                                       warehouse_id BIGINT NOT NULL,

                                       reason VARCHAR(500) NOT NULL,
                                       note VARCHAR(1000),

                                       status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

                                       created_by_id BIGINT NOT NULL,
                                       submitted_by_id BIGINT,
                                       approved_by_id BIGINT,
                                       rejected_by_id BIGINT,
                                       posted_by_id BIGINT,

                                       rejection_reason VARCHAR(500),

                                       created_at DATETIME(6),
                                       submitted_at DATETIME(6),
                                       approved_at DATETIME(6),
                                       rejected_at DATETIME(6),
                                       posted_at DATETIME(6),

                                       version BIGINT NOT NULL DEFAULT 0,

                                       PRIMARY KEY (id),

                                       CONSTRAINT uk_inventory_adjustment_branch_number
                                           UNIQUE (branch_id, adjustment_number),

                                       CONSTRAINT fk_adjustment_branch
                                           FOREIGN KEY (branch_id) REFERENCES branches(id),

                                       CONSTRAINT fk_adjustment_warehouse
                                           FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),

                                       CONSTRAINT fk_adjustment_created_by
                                           FOREIGN KEY (created_by_id) REFERENCES users(id),

                                       CONSTRAINT fk_adjustment_submitted_by
                                           FOREIGN KEY (submitted_by_id) REFERENCES users(id),

                                       CONSTRAINT fk_adjustment_approved_by
                                           FOREIGN KEY (approved_by_id) REFERENCES users(id),

                                       CONSTRAINT fk_adjustment_rejected_by
                                           FOREIGN KEY (rejected_by_id) REFERENCES users(id),

                                       CONSTRAINT fk_adjustment_posted_by
                                           FOREIGN KEY (posted_by_id) REFERENCES users(id),

                                       INDEX idx_adjustment_branch_status (branch_id, status),
                                       INDEX idx_adjustment_warehouse (warehouse_id),
                                       INDEX idx_adjustment_created_at (created_at)
) ENGINE=InnoDB;


-- =====================================================
-- Inventory Adjustment Lines
-- =====================================================

CREATE TABLE inventory_adjustment_lines (
                                            id BIGINT NOT NULL AUTO_INCREMENT,

                                            adjustment_id BIGINT NOT NULL,
                                            inventory_id BIGINT NOT NULL,

                                            system_quantity INT NOT NULL,
                                            counted_quantity INT NOT NULL,
                                            adjustment_quantity INT NOT NULL,

                                            line_reason VARCHAR(500),

                                            PRIMARY KEY (id),

                                            CONSTRAINT uk_adjustment_inventory
                                                UNIQUE (adjustment_id, inventory_id),

                                            CONSTRAINT fk_adjustment_line_header
                                                FOREIGN KEY (adjustment_id)
                                                    REFERENCES inventory_adjustments(id)
                                                    ON DELETE CASCADE,

                                            CONSTRAINT fk_adjustment_line_inventory
                                                FOREIGN KEY (inventory_id)
                                                    REFERENCES inventories(id),

                                            INDEX idx_adjustment_line_inventory (inventory_id)
) ENGINE=InnoDB;
