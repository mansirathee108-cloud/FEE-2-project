-- Oakridge Smart City Database Schema
-- Run this to initialize the database

CREATE DATABASE IF NOT EXISTS oakridge_city CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE oakridge_city;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- City submissions table
CREATE TABLE IF NOT EXISTS city_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    source VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    text TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Restaurant feedback table
CREATE TABLE IF NOT EXISTS restaurant_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    restaurant_name VARCHAR(100) NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    review_text TEXT,
    is_complaint BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Health appointments table
CREATE TABLE IF NOT EXISTS health_appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    appointment_type VARCHAR(100) NOT NULL,
    appointment_date DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'BOOKED',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Panic mode table
CREATE TABLE IF NOT EXISTS panic_state (
    id INT PRIMARY KEY DEFAULT 1,
    panic_active BOOLEAN DEFAULT FALSE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT single_row CHECK (id = 1)
);

-- Restaurants table (3NF: no transitive dependencies)
CREATE TABLE IF NOT EXISTS restaurants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    cuisine VARCHAR(50) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_restaurant_name (name)
);

-- Restaurant menus table (3NF: no transitive dependencies, references restaurants)
CREATE TABLE IF NOT EXISTS restaurant_menus (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    restaurant_id BIGINT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2),
    category VARCHAR(50),
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    INDEX idx_restaurant_id (restaurant_id)
);

-- Insert default users (password is SHA2(CONCAT('password', 'salt'), 256))
INSERT IGNORE INTO users (username, password_hash, role, is_active) VALUES
('mayor', SHA2(CONCAT('WorldwidePersonality1', 'salt'), 256), 'MAYOR', TRUE),
('police', SHA2(CONCAT('WorldwidePersonality1', 'salt'), 256), 'POLICE', TRUE),
('restaurant', SHA2(CONCAT('WorldwidePersonality1', 'salt'), 256), 'RESTAURANT', TRUE),
('citizen', SHA2(CONCAT('WorldwidePersonality1', 'salt'), 256), 'CITIZEN', TRUE);

-- Insert sample restaurants
INSERT IGNORE INTO restaurants (name, cuisine, address, phone, is_active) VALUES
('Greggs', 'Bakery', '123 High Street, Oakridge', '+91-9876543210', TRUE),
('McNeuros', 'Fast Food', '456 Mall Road, Oakridge', '+91-9876543211', TRUE),
('McCrelly', 'Burgers', '789 Food Court, Oakridge', '+91-9876543212', TRUE),
("Vedal's Rum Factory", 'Caribbean', '321 Beach Avenue, Oakridge', '+91-9876543213', TRUE);

-- Insert sample menu items for Greggs
INSERT IGNORE INTO restaurant_menus (restaurant_id, item_name, price, category, is_available) VALUES
((SELECT id FROM restaurants WHERE name = 'Greggs'), "Gregg's Chicken Bake", 120.00, 'Main', TRUE),
((SELECT id FROM restaurants WHERE name = 'Greggs'), "Vedal special Chicken Bake", 150.00, 'Main', TRUE),
((SELECT id FROM restaurants WHERE name = 'Greggs'), 'Choco chip cookie', 40.00, 'Dessert', TRUE),
((SELECT id FROM restaurants WHERE name = 'Greggs'), 'Strawberry cookie', 40.00, 'Dessert', TRUE),
((SELECT id FROM restaurants WHERE name = 'Greggs'), 'Strawberry tart', 80.00, 'Dessert', TRUE),
((SELECT id FROM restaurants WHERE name = 'Greggs'), 'Sausage roll', 60.00, 'Snack', TRUE),
((SELECT id FROM restaurants WHERE name = 'Greggs'), 'Cheese and onion bake', 100.00, 'Main', TRUE),
((SELECT id FROM restaurants WHERE name = 'Greggs'), 'Chocolate brownie', 70.00, 'Dessert', TRUE);

-- Insert sample menu items for McNeuros
INSERT IGNORE INTO restaurant_menus (restaurant_id, item_name, price, category, is_available) VALUES
((SELECT id FROM restaurants WHERE name = 'McNeuros'), 'Cookies', 50.00, 'Dessert', TRUE),
((SELECT id FROM restaurants WHERE name = 'McNeuros'), 'Neuro burger', 180.00, 'Main', TRUE),
((SELECT id FROM restaurants WHERE name = 'McNeuros'), 'Neuro fries', 80.00, 'Side', TRUE),
((SELECT id FROM restaurants WHERE name = 'McNeuros'), 'Milkshake', 100.00, 'Drink', TRUE);

-- Insert sample menu items for McCrelly
INSERT IGNORE INTO restaurant_menus (restaurant_id, item_name, price, category, is_available) VALUES
((SELECT id FROM restaurants WHERE name = 'McCrelly'), 'McCrelly combo', 220.00, 'Combo', TRUE),
((SELECT id FROM restaurants WHERE name = 'McCrelly'), 'McCrelly double combo', 300.00, 'Combo', TRUE),
((SELECT id FROM restaurants WHERE name = 'McCrelly'), 'Crelly fries', 90.00, 'Side', TRUE),
((SELECT id FROM restaurants WHERE name = 'McCrelly'), 'Crelly shake', 110.00, 'Drink', TRUE);

-- Insert sample menu items for Vedal's Rum Factory
INSERT IGNORE INTO restaurant_menus (restaurant_id, item_name, price, category, is_available) VALUES
((SELECT id FROM restaurants WHERE name = "Vedal's Rum Factory"), 'Rum', 200.00, 'Drink', TRUE),
((SELECT id FROM restaurants WHERE name = "Vedal's Rum Factory"), 'Beer', 150.00, 'Drink', TRUE),
((SELECT id FROM restaurants WHERE name = "Vedal's Rum Factory"), 'Wine', 300.00, 'Drink', TRUE),
((SELECT id FROM restaurants WHERE name = "Vedal's Rum Factory"), 'Champaigne', 500.00, 'Drink', TRUE),
((SELECT id FROM restaurants WHERE name = "Vedal's Rum Factory"), 'Spiced rum', 250.00, 'Drink', TRUE),
((SELECT id FROM restaurants WHERE name = "Vedal's Rum Factory"), 'Rum tasting flight', 400.00, 'Drink', TRUE),
((SELECT id FROM restaurants WHERE name = "Vedal's Rum Factory"), 'Rum punch', 180.00, 'Drink', TRUE);

-- Initialize panic state
INSERT IGNORE INTO panic_state (id, panic_active) VALUES (1, FALSE);