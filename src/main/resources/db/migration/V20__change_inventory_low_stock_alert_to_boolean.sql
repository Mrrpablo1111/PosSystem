
-- Convert low_stock_alert from INTEGER to BOOLEAN-compatible BIT(1).

-- Preserve existing values:
-- NULL or 0     -> false
-- Any nonzero   -> true

UPDATE inventories
SET low_stock_alert = CASE
                          WHEN low_stock_alert IS NOT NULL
                              AND low_stock_alert <> 0
                              THEN 1
                          ELSE 0
    END;

-- Change the column type and set the default.
ALTER TABLE inventories
    MODIFY COLUMN low_stock_alert BIT(1) NOT NULL DEFAULT b'1';
