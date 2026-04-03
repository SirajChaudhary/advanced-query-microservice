-- Drop existing tables if present
DROP TABLE IF EXISTS order_products CASCADE;
DROP TABLE IF EXISTS product_categories CASCADE;
DROP TABLE IF EXISTS profiles CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS addresses CASCADE;

-- Drop stored function if exists
DROP FUNCTION IF EXISTS get_total_revenue_by_user CASCADE;


-- ============================================================
-- DATABASE SCHEMA: advanced-query-microservice
-- ============================================================
-- NOTE:
-- - CREATE DATABASE must be executed separately
-- - This script assumes database already exists
--
-- Example:
--   CREATE DATABASE advanced_query_db;
--   \c advanced_query_db;
-- ============================================================


-- ------------------------------------------------------------
-- USERS TABLE
-- ------------------------------------------------------------
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    age INT,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    is_deleted BOOLEAN DEFAULT FALSE   -- added
);


-- ------------------------------------------------------------
-- ADDRESSES TABLE
-- ------------------------------------------------------------
CREATE TABLE addresses (
    id BIGSERIAL PRIMARY KEY,
    city VARCHAR(255),
    state VARCHAR(255),
    country VARCHAR(255)
);


-- ------------------------------------------------------------
-- PRODUCTS TABLE
-- ------------------------------------------------------------
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price NUMERIC(15,2) NOT NULL,
    stock INT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);


-- ------------------------------------------------------------
-- CATEGORIES TABLE
-- ------------------------------------------------------------
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    description TEXT
);


-- ------------------------------------------------------------
-- ORDERS TABLE
-- ------------------------------------------------------------
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_number VARCHAR(100),
    total_amount NUMERIC(15,2) NOT NULL,
    status VARCHAR(50),
    order_date TIMESTAMP,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0,          -- added

    CONSTRAINT fk_order_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);


-- ------------------------------------------------------------
-- ORDER_PRODUCTS (JOIN TABLE)
-- ------------------------------------------------------------
CREATE TABLE order_products (
    order_id BIGINT,
    product_id BIGINT,

    PRIMARY KEY (order_id, product_id),

    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);


-- ------------------------------------------------------------
-- PRODUCT_CATEGORIES (JOIN TABLE)
-- ------------------------------------------------------------
CREATE TABLE product_categories (
    product_id BIGINT,
    category_id BIGINT,

    PRIMARY KEY (product_id, category_id),

    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);


-- ------------------------------------------------------------
-- INDEXES (IMPORTANT FOR PERFORMANCE)
-- ------------------------------------------------------------

-- Entity-Level Index (Optional JPA Way)
--
-- Example in User.java:
-- @Table(
--     name = "users",
--     indexes = {
--         @Index(name = "idx_users_email", columnList = "email"),
--         @Index(name = "idx_users_status", columnList = "status")
--     }
-- )
--
-- Why indexes:
-- - Improves query performance
-- - Helps WHERE, JOIN, ORDER BY operations

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_products_price ON products(price);


-- ------------------------------------------------------------
-- STORED PROCEDURE (POSTGRES FUNCTION)
-- ------------------------------------------------------------

-- Concept:
-- Heavy aggregation handled inside database
-- Improves performance and reduces data transfer

CREATE OR REPLACE FUNCTION get_total_revenue_by_user(p_user_id BIGINT)
RETURNS NUMERIC AS $$
BEGIN
    RETURN (
        SELECT COALESCE(SUM(total_amount), 0)
        FROM orders
        WHERE user_id = p_user_id
    );
END;
$$ LANGUAGE plpgsql;


-- ------------------------------------------------------------
-- QUERY OPTIMIZATION TIPS
-- ------------------------------------------------------------

-- 1. Avoid SELECT *
--    Use projections (DTO / interface-based queries)

-- 2. Use pagination
--    Pageable pageable

-- 3. Use fetch join carefully
--    Avoid over-fetching

-- 4. Use indexes on:
--    - WHERE clause fields
--    - JOIN columns
--    - ORDER BY columns

-- IMPORTANT:
-- Index improves reads but slows writes
--
-- So:
-- - Don’t over-index
-- - Index only frequently queried fields