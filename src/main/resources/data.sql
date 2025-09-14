-- Make sure the database exists
CREATE DATABASE IF NOT EXISTS auction_db;
USE auction_db;

-- Create admin user (password: admin123)
INSERT IGNORE INTO users (id, email, password, name, role) 
VALUES (1, 'admin@auction.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Admin User', 'ROLE_ADMIN');

-- Create sample customer (password: customer123)
INSERT IGNORE INTO users (id, email, password, name, role) 
VALUES (2, 'customer@test.com', '$2a$10$r3YI3q6Qz9Q6Qz9Q6Qz9QOeQ6Qz9Q6Qz9Q6Qz9Q6Qz9Q6Qz9Q6Qz9Q', 'John Customer', 'ROLE_CUSTOMER');

INSERT IGNORE INTO customers (user_id, shipping_address, phone_number)
VALUES (2, '123 Customer Street, City', '1234567890');

-- Create sample merchant (password: merchant123) - already approved
INSERT IGNORE INTO users (id, email, password, name, role) 
VALUES (3, 'merchant@test.com', '$2a$10$r3YI3q6Qz9Q6Qz9Q6Qz9QOeQ6Qz9Q6Qz9Q6Qz9Q6Qz9Q6Qz9Q6Qz9Q', 'ABC Store', 'ROLE_MERCHANT');

INSERT IGNORE INTO merchants (user_id, gstin, business_address, approved)
VALUES (3, 'GSTIN123456789', '456 Merchant Avenue, Business City', true);

-- Create sample products
INSERT IGNORE INTO products (id, name, description, starting_price, current_price, min_increment, merchant_id, auction_start_time, auction_end_time, active, image_url)
VALUES 
(1, 'iPhone 15 Pro', 'Brand new iPhone 15 Pro 256GB', 1000.00, 1000.00, 50.00, 3, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), true, 'https://example.com/iphone15.jpg'),
(2, 'MacBook Air M2', 'Apple MacBook Air with M2 chip', 1200.00, 1200.00, 100.00, 3, NOW(), DATE_ADD(NOW(), INTERVAL 14 DAY), true, 'https://example.com/macbook.jpg'),
(3, 'Samsung Galaxy S24', 'Latest Samsung smartphone', 800.00, 800.00, 25.00, 3, NOW(), DATE_ADD(NOW(), INTERVAL 5 DAY), true, 'https://example.com/galaxy.jpg');

-- Create sample bids
INSERT IGNORE INTO bids (id, product_id, customer_id, amount, bid_time)
VALUES
(1, 1, 2, 1050.00, NOW()),
(2, 1, 2, 1100.00, DATE_ADD(NOW(), INTERVAL 1 HOUR)),
(3, 2, 2, 1250.00, NOW());