
CREATE TABLE shift_reports (
                               id BIGINT NOT NULL AUTO_INCREMENT,

                               shift_start DATETIME(6) NOT NULL,
                               shift_end DATETIME(6) NULL,

                               total_sales DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                               total_refunds DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                               net_sale DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                               total_order INT NOT NULL DEFAULT 0,

                               opening_cash DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                               closing_cash DECIMAL(15,2) NULL,
                               expected_cash DECIMAL(15,2) NULL,
                               cash_difference DECIMAL(15,2) NULL,

                               cashier_id BIGINT NOT NULL,
                               branch_id BIGINT NOT NULL,

                               version BIGINT NOT NULL DEFAULT 0,

                               PRIMARY KEY (id),

                               INDEX idx_shift_cashier (cashier_id),
                               INDEX idx_shift_branch (branch_id),
                               INDEX idx_shift_start (shift_start),

                               CONSTRAINT fk_shift_report_cashier
                                   FOREIGN KEY (cashier_id) REFERENCES users(id),

                               CONSTRAINT fk_shift_report_branch
                                   FOREIGN KEY (branch_id) REFERENCES branches(id)
) ENGINE=InnoDB;
