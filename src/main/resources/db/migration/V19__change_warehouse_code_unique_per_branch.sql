
-- Remove the existing global unique constraint on warehouse code.
ALTER TABLE warehouses
DROP INDEX UK6herdbg4x5wp6gkor8epv73oc;

-- Warehouse code must be unique only within the same branch.
ALTER TABLE warehouses
    ADD CONSTRAINT uk_warehouse_branch_code
        UNIQUE (branch_id, code);
