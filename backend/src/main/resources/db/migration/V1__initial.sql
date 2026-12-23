CREATE TABLE categories (
    id UUID PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE
);
CREATE TABLE products (
    id UUID PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    category_id UUID NOT NULL REFERENCES categories(id),
    unit VARCHAR(12) NOT NULL,
    price_cents BIGINT NOT NULL CHECK (price_cents >= 0),
    active BOOLEAN NOT NULL,
    visible BOOLEAN NOT NULL,
    version BIGINT NOT NULL
);
CREATE TABLE sales (
    id UUID PRIMARY KEY,
    request_id UUID NOT NULL UNIQUE,
    request_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    method VARCHAR(16) NOT NULL,
    total_cents BIGINT NOT NULL CHECK (total_cents >= 0),
    received_cents BIGINT NOT NULL,
    change_cents BIGINT NOT NULL
);
CREATE TABLE sale_items (
    id UUID PRIMARY KEY,
    sale_id UUID NOT NULL REFERENCES sales(id),
    product_id UUID NOT NULL REFERENCES products(id),
    product_name VARCHAR(160) NOT NULL,
    unit_price_cents BIGINT NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity BETWEEN 1 AND 999)
);
CREATE INDEX idx_sale_items_sale ON sale_items(sale_id);
