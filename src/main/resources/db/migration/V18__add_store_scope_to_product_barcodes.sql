-- 1. Add store_id as nullable first
ALTER TABLE product_barcodes
    ADD COLUMN store_id BIGINT NULL;

-- 2. Populate store_id from the associated product
UPDATE product_barcodes pb
    JOIN products p ON p.id = pb.product_id
    SET pb.store_id = p.store_id;

-- 3. Make store_id mandatory
ALTER TABLE product_barcodes
    MODIFY COLUMN store_id BIGINT NOT NULL;

-- 4. Remove global barcode uniqueness
ALTER TABLE product_barcodes
DROP INDEX uk_product_barcode;

-- 5. Add store-scoped barcode uniqueness
ALTER TABLE product_barcodes
    ADD CONSTRAINT uk_product_barcodes_store_barcode
        UNIQUE (store_id, barcode);