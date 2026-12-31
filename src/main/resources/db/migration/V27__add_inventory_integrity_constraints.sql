-- V27: Add inventory integrity constraints

ALTER TABLE inventories
DROP FOREIGN KEY fk_inventory_warehouse,

    MODIFY COLUMN warehouse_id BIGINT NOT NULL,

    ADD COLUMN variant_key BIGINT
        GENERATED ALWAYS AS (
            COALESCE(product_variant_id, 0)
        ) STORED,

DROP INDEX uk_inventory_warehouse_product_variant,

    ADD UNIQUE KEY uk_inventory_branch_warehouse_product_variant (
        branch_id,
        warehouse_id,
        product_id,
        variant_key
    ),

    ADD CONSTRAINT fk_inventory_warehouse_v27
        FOREIGN KEY (warehouse_id)
        REFERENCES warehouses (id),

    ADD CONSTRAINT chk_inventory_quantity_nonnegative
        CHECK (quantity >= 0),

    ADD CONSTRAINT chk_inventory_reserved_nonnegative
        CHECK (reserved_quantity >= 0),

    ADD CONSTRAINT chk_inventory_reserved_lte_quantity
        CHECK (reserved_quantity <= quantity),

    ADD CONSTRAINT chk_inventory_reorder_nonnegative
        CHECK (reorder_level >= 0);