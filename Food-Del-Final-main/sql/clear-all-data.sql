-- Clear All Dummy/Seed Data
-- This script removes all test data while keeping user accounts

-- ============================================
-- DELIVERY DATABASE
-- ============================================
USE delivery_db;

SET FOREIGN_KEY_CHECKS = 0;

-- Clear delivery-related tables
TRUNCATE TABLE agent_locations;
TRUNCATE TABLE agent_performance;
TRUNCATE TABLE agent_ratings;
TRUNCATE TABLE agent_schedules;
TRUNCATE TABLE deliveries;
TRUNCATE TABLE delivery_agents;

SET FOREIGN_KEY_CHECKS = 1;

SELECT '✓ Delivery database cleared' as status;

-- ============================================
-- ORDER DATABASE
-- ============================================
USE order_db;

SET FOREIGN_KEY_CHECKS = 0;

-- Clear order-related tables
TRUNCATE TABLE order_items;
TRUNCATE TABLE orders;

SET FOREIGN_KEY_CHECKS = 1;

SELECT '✓ Order database cleared' as status;

-- ============================================
-- PAYMENT DATABASE
-- ============================================
USE payment_db;

SET FOREIGN_KEY_CHECKS = 0;

-- Clear payment-related tables
TRUNCATE TABLE payments;
-- Keep payment_options as they are system data

SET FOREIGN_KEY_CHECKS = 1;

SELECT '✓ Payment database cleared' as status;

-- ============================================
-- RESTAURANT DATABASE
-- ============================================
USE restaurant_db;

SET FOREIGN_KEY_CHECKS = 0;

-- Clear restaurant-related tables
TRUNCATE TABLE menu_items;
TRUNCATE TABLE restaurants;

SET FOREIGN_KEY_CHECKS = 1;

SELECT '✓ Restaurant database cleared' as status;

-- ============================================
-- USER DATABASE
-- ============================================
USE user_db;

-- Keep users table - only show what we have
SELECT '✓ User database kept (users preserved)' as status;
SELECT CONCAT('Total users: ', COUNT(*)) as info FROM users;
SELECT id, name, email, role FROM users ORDER BY role, id;

-- ============================================
-- SUMMARY
-- ============================================
SELECT '========================================' as '';
SELECT 'DATABASE CLEANUP COMPLETE' as '';
SELECT '========================================' as '';
SELECT '' as '';
SELECT 'Cleared:' as '';
SELECT '  ✓ All deliveries and delivery agents' as '';
SELECT '  ✓ All orders and order items' as '';
SELECT '  ✓ All payments' as '';
SELECT '  ✓ All restaurants and menu items' as '';
SELECT '  ✓ All agent performance data' as '';
SELECT '' as '';
SELECT 'Preserved:' as '';
SELECT '  ✓ User accounts' as '';
SELECT '  ✓ Payment options (system data)' as '';
SELECT '' as '';
SELECT 'You can now start fresh with clean data!' as '';
