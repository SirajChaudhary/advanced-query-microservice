-- ============================================================
-- SAMPLE DATA: advanced-query-microservice
-- ============================================================


-- ------------------------------------------------------------
-- USERS
-- ------------------------------------------------------------
INSERT INTO users (name, email, age, status, created_at)
VALUES
('Siraj Chaudhary', 'siraj.chaudhary@gmail.com', 36, 'ACTIVE', NOW()),
('Amit Sharma', 'amit.sharma@company.com', 32, 'ACTIVE', NOW()),
('John Doe', 'john.doe@gmail.com', 39, 'INACTIVE', NOW()),
('Neha Singh', 'neha.singh@gmail.com', 27, 'ACTIVE', NOW()),
('Jeff Bezos', 'jeff.bezos@gmail.com', 48, 'ACTIVE', NOW());


-- ------------------------------------------------------------
-- CATEGORIES
-- ------------------------------------------------------------
INSERT INTO categories (name, description)
VALUES
('Electronics', 'Electronic gadgets and devices'),
('Smartphones', 'Mobile phones and smartphones'),
('Audio Accessories', 'Headphones, earbuds and audio devices');


-- ------------------------------------------------------------
-- PRODUCTS
-- ------------------------------------------------------------
INSERT INTO products (name, description, price, stock, created_at)
VALUES
('iPhone 14 Pro', 'Apple flagship smartphone with A16 chip', 129999, 8, NOW()),
('Samsung Galaxy S23', 'Samsung premium Android smartphone', 89999, 12, NOW()),
('Sony WH-1000XM5', 'Noise cancelling wireless headphones', 29999, 25, NOW());


-- ------------------------------------------------------------
-- PRODUCT_CATEGORIES (RELATION)
-- ------------------------------------------------------------
INSERT INTO product_categories (product_id, category_id)
VALUES
(1, 1),
(1, 2),
(2, 1),
(2, 2),
(3, 3);


-- ------------------------------------------------------------
-- ORDERS
-- ------------------------------------------------------------
INSERT INTO orders (order_number, total_amount, status, order_date, user_id, created_at)
VALUES
('ORD1001', 129999, 'COMPLETED', NOW(), 1, NOW()),
('ORD1002', 89999, 'PROCESSING', NOW(), 2, NOW()),
('ORD1003', 29999, 'COMPLETED', NOW(), 1, NOW());


-- ------------------------------------------------------------
-- ORDER_PRODUCTS (RELATION)
-- ------------------------------------------------------------
INSERT INTO order_products (order_id, product_id)
VALUES
(1, 1),
(2, 2),
(3, 3);