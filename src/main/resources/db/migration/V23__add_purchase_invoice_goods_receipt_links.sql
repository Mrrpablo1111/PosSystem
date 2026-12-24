
-- V21: Link purchase invoice items to their PO and goods receipt items.
-- Nullable initially to preserve existing invoice records.

ALTER TABLE purchase_invoice_items
    ADD COLUMN purchase_order_item_id BIGINT NULL,
    ADD COLUMN goods_receipt_item_id BIGINT NULL;

-- Foreign keys
ALTER TABLE purchase_invoice_items
    ADD CONSTRAINT fk_pii_purchase_order_item
        FOREIGN KEY (purchase_order_item_id)
            REFERENCES purchase_order_items(id);

ALTER TABLE purchase_invoice_items
    ADD CONSTRAINT fk_pii_goods_receipt_item
        FOREIGN KEY (goods_receipt_item_id)
            REFERENCES goods_receipt_items(id);

-- Indexes for invoice validation and reporting
CREATE INDEX idx_pii_purchase_order_item
    ON purchase_invoice_items(purchase_order_item_id);

CREATE INDEX idx_pii_goods_receipt_item
    ON purchase_invoice_items(goods_receipt_item_id);
