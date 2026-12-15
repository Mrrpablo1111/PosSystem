
-- ============================================================
-- V21: Improve Inventory Transaction Reference
-- ============================================================

-- 1. Add source document line reference.
-- Example:
-- reference_id      = GoodsReceipt ID
-- reference_line_id = GoodsReceiptItem ID

ALTER TABLE inventory_transactions
    ADD COLUMN reference_line_id BIGINT NULL
    AFTER reference_id;


-- 2. Add index for finding transactions by source document line.

CREATE INDEX idx_invtxn_reference_line
    ON inventory_transactions (
                               reference_type,
                               reference_line_id
        );


-- 3. Prevent zero-quantity stock movements.

ALTER TABLE inventory_transactions
    ADD CONSTRAINT chk_invtxn_quantity_nonzero
        CHECK (quantity <> 0);
