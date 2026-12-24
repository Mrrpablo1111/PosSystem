
-- Change purchase invoice status from MySQL ENUM to VARCHAR.
-- Supports DRAFT, APPROVED, POSTED, CANCELLED and future statuses.

ALTER TABLE purchase_invoices
    MODIFY COLUMN status VARCHAR(30) NOT NULL;
