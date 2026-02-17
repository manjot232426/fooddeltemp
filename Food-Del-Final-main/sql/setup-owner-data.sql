-- Setup owner test data for Food Delivery System
-- Run this to create a test restaurant and menu items for the owner

USE restaurant_db;

-- Get owner ID from user database
SET @owner_id = (SELECT id FROM user_db.users WHERE email = 'owner@fooddel.com' LIMIT 1);

-- Display owner info
SELECT CONCAT('Setting up restaurant for owner: ', name, ' (ID: ', id, ')') as info
FROM user_db.users WHERE id = @owner_id;

-- Create restaurant
INSERT INTO restaurants (name, address, phone, cuisine_type, description, owner_id, active, rating, created_at, updated_at)
VALUES (
  'Bella Italia',
  '123 Main St, Downtown, City 12345',
  '+1-555-0100',
  'Italian',
  'Authentic Italian cuisine with fresh ingredients and traditional recipes',
  @owner_id,
  true,
  4.5,
  NOW(),
  NOW()
);

SET @restaurant_id = LAST_INSERT_ID();

-- Add menu items
INSERT INTO menu_items (name, description, price, category, restaurant_id, available, image_url, created_at, updated_at)
VALUES 
('Margherita Pizza', 'Classic pizza with tomato sauce, fresh mozzarella, and basil', 12.99, 'Pizza', @restaurant_id, true, 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=400', NOW(), NOW()),
('Pepperoni Pizza', 'Traditional pizza loaded with pepperoni and mozzarella cheese', 14.99, 'Pizza', @restaurant_id, true, 'https://images.unsplash.com/photo-1628840042765-356cda07504e?w=400', NOW(), NOW()),
('Quattro Formaggi', 'Four cheese pizza with mozzarella, gorgonzola, parmesan, and fontina', 15.99, 'Pizza', @restaurant_id, true, 'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=400', NOW(), NOW()),
('Caesar Salad', 'Fresh romaine lettuce with caesar dressing, croutons, and parmesan', 8.99, 'Salad', @restaurant_id, true, 'https://images.unsplash.com/photo-1546793665-c74683f339c1?w=400', NOW(), NOW()),
('Caprese Salad', 'Fresh mozzarella, tomatoes, and basil with balsamic glaze', 9.99, 'Salad', @restaurant_id, true, 'https://images.unsplash.com/photo-1592417817098-8fd3d9eb14a5?w=400', NOW(), NOW()),
('Spaghetti Carbonara', 'Creamy pasta with bacon, eggs, parmesan, and black pepper', 14.99, 'Pasta', @restaurant_id, true, 'https://images.unsplash.com/photo-1612874742237-6526221588e3?w=400', NOW(), NOW()),
('Fettuccine Alfredo', 'Rich and creamy pasta with parmesan cheese sauce', 13.99, 'Pasta', @restaurant_id, true, 'https://images.unsplash.com/photo-1645112411341-6c4fd023714a?w=400', NOW(), NOW()),
('Lasagna', 'Layered pasta with meat sauce, ricotta, and mozzarella', 15.99, 'Pasta', @restaurant_id, true, 'https://images.unsplash.com/photo-1574894709920-11b28e7367e3?w=400', NOW(), NOW()),
('Penne Arrabbiata', 'Spicy tomato sauce with garlic and red chili peppers', 12.99, 'Pasta', @restaurant_id, true, 'https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=400', NOW(), NOW()),
('Tiramisu', 'Classic Italian dessert with coffee-soaked ladyfingers and mascarpone', 6.99, 'Dessert', @restaurant_id, true, 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400', NOW(), NOW()),
('Panna Cotta', 'Creamy Italian dessert with berry compote', 5.99, 'Dessert', @restaurant_id, true, 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=400', NOW(), NOW()),
('Gelato', 'Italian ice cream - ask for available flavors', 4.99, 'Dessert', @restaurant_id, true, 'https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=400', NOW(), NOW());

-- Display results
SELECT '✓ Restaurant created successfully!' as status;
SELECT id, name, address, phone, cuisine_type, active, rating 
FROM restaurants WHERE id = @restaurant_id;

SELECT '✓ Menu items created successfully!' as status;
SELECT id, name, price, category, available 
FROM menu_items WHERE restaurant_id = @restaurant_id
ORDER BY category, name;

SELECT CONCAT('Total menu items: ', COUNT(*)) as summary
FROM menu_items WHERE restaurant_id = @restaurant_id;
