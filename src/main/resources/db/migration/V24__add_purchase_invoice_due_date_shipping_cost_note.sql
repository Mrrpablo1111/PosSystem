-- Add due date, shipping cost, and note to purchase invoices.

ALTER TABLE purchase_invoices
    ADD COLUMN due_date DATE NULL,
    ADD COLUMN shipping_cost DECIMAL(19, 4) NOT NULL DEFAULT 0.0000,
    ADD COLUMN note VARCHAR(1000) NULL;