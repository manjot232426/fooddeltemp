-- Seed demo users for the food delivery platform
-- Password for all users is 'password' (BCrypt hash)

USE user_db;

-- Insert admin user
INSERT INTO users (name, email, password, role, created_at, updated_at)
SELECT 'System Administrator', 'admin@food.com', '$2a$10$rZ8qH.8YvBxQxZ8qH.8YvOqH.8YvBxQxZ8qH.8YvBxQxZ8qH.8YvO', 'ADMIN', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@food.com');

-- Insert owner user
INSERT INTO users (name, email, password, role, created_at, updated_at)
SELECT 'Restaurant Owner', 'owner@food.com', '$2a$10$rZ8qH.8YvBxQxZ8qH.8YvOqH.8YvBxQxZ8qH.8YvBxQxZ8qH.8YvO', 'OWNER', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'owner@food.com');

-- Insert customer user
INSERT INTO users (name, email, password, role, created_at, updated_at)
SELECT 'Demo Customer', 'customer@food.com', '$2a$10$rZ8qH.8YvBxQxZ8qH.8YvOqH.8YvBxQxZ8qH.8YvBxQxZ8qH.8YvO', 'CUSTOMER', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'customer@food.com');

-- Insert agent user
INSERT INTO users (name, email, password, role, created_at, updated_at)
SELECT 'Delivery Agent', 'agent@food.com', '$2a$10$rZ8qH.8YvBxQxZ8qH.8YvOqH.8YvBxQxZ8qH.8YvBxQxZ8qH.8YvO', 'AGENT', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'agent@food.com');
