CREATE TABLE products (
    sku      VARCHAR(100) PRIMARY KEY,
    name     VARCHAR(255) NOT NULL,
    quantity INTEGER      NOT NULL DEFAULT 0 CHECK (quantity >= 0)
);
