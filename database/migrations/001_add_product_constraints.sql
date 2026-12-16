BEGIN;

ALTER TABLE products
    ADD CONSTRAINT products_price_check
        CHECK (price >= 0);

ALTER TABLE products
    ADD CONSTRAINT products_stock_check
        CHECK (stock >= 0);

ALTER TABLE products
    ALTER COLUMN price SET NOT NULL,
ALTER COLUMN stock SET NOT NULL;

COMMIT;