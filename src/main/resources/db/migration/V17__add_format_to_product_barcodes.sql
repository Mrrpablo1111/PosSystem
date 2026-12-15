-- Add barcode format
ALTER TABLE product_barcodes
    ADD COLUMN format VARCHAR(20) NOT NULL DEFAULT 'CODE_128';
