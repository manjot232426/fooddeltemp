# Owner Pages Fix - Quick Solution

## Issues Found

### 1. OwnerOrders Page - Keeps Loading
**Problem:** 
- Trying to fetch owner's restaurant using `restaurantService.getByOwner(ownerId)`
- If no restaurant exists or API fails, page stays in loading state forever
- No error handling for missing restaurants

### 2. OwnerRestaurants Page - Can't Add Restaurant
**Problem:**
- "Add New Restaurant" button has no onClick handler
- No form/modal to create restaurant
- Button is just UI, not functional

### 3. OwnerMenu Page - Can't Add Menu Items
**Problem:**
- Similar to restaurants - no functionality implemented
- Just UI buttons without handlers

## Quick Fix Solution

### Option 1: Create Test Data Directly in Database (Fastest)

```sql
-- Connect to MySQL
docker exec -it mysqldb mysql -uroot -proot

-- Switch to restaurant database
USE restaurant_db;

-- Get owner user ID first
SELECT id, name, email FROM user_db.users WHERE role = 'OWNER';
-- Note the owner ID (e.g., 2)

-- Create a test restaurant
INSERT INTO restaurants (name, address, phone, cuisine_type, description, owner_id, active, rating, created_at, updated_at)
VALUES (
  'Test Restaurant',
  '123 Main St, City, State 12345',
  '+1234567890',
  'Italian',
  'A test restaurant for development',
  2,  -- Replace with actual owner ID
  true,
  4.5,
  NOW(),
  NOW()
);

-- Get the restaurant ID
SELECT id, name, owner_id FROM restaurants WHERE owner_id = 2;
-- Note the restaurant ID (e.g., 1)

-- Add menu items
INSERT INTO menu_items (name, description, price, category, restaurant_id, available, image_url, created_at, updated_at)
VALUES 
('Margherita Pizza', 'Classic pizza with tomato and mozzarella', 12.99, 'Main', 1, true, 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002', NOW(), NOW()),
('Caesar Salad', 'Fresh romaine lettuce with caesar dressing', 8.99, 'Appetizer', 1, true, 'https://images.unsplash.com/photo-1546793665-c74683f339c1', NOW(), NOW()),
('Spaghetti Carbonara', 'Creamy pasta with bacon', 14.99, 'Main', 1, true, 'https://images.unsplash.com/photo-1612874742237-6526221588e3', NOW(), NOW());

-- Verify
SELECT * FROM restaurants WHERE owner_id = 2;
SELECT * FROM menu_items WHERE restaurant_id = 1;
```

### Option 2: Use API to Create Restaurant

```powershell
# Login as owner first to get token
$loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"email":"owner@fooddel.com","password":"password"}'

$token = $loginResponse.token
$ownerId = $loginResponse.userId

# Create restaurant
$restaurant = @{
    name = "Test Restaurant"
    address = "123 Main St, City, State 12345"
    phone = "+1234567890"
    cuisineType = "Italian"
    description = "A test restaurant"
    ownerId = $ownerId
    active = $true
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/restaurants" `
  -Method POST `
  -ContentType "application/json" `
  -Headers @{
    "Authorization" = "Bearer $token"
  } `
  -Body $restaurant
```

## Testing After Fix

### Test OwnerOrders Page

1. **Create test data** (use Option 1 above)

2. **Create an order as customer:**
   - Login as customer
   - Browse restaurants
   - Add items to cart
   - Place order

3. **View as owner:**
   - Login as owner: `owner@fooddel.com`
   - Go to Orders page
   - Should now load and show orders
   - Can change status via dropdown

### Test OwnerRestaurants Page

1. **After creating restaurant in database:**
   - Login as owner
   - Go to Restaurants page
   - Should see "Test Restaurant"
   - Can toggle open/closed status

2. **Verify functionality:**
   - Toggle switch should work
   - Restaurant status should update
   - Stats should display

## Temporary Workaround for Loading Issue

If you want to test other features while restaurant pages are being fixed, you can:

1. **Skip owner flow** - Create orders directly in database
2. **Use admin panel** - Assign deliveries from admin
3. **Focus on agent testing** - The agent pages are fully functional

## Complete Fix (Requires Code Changes)

To fully fix the owner pages, we need to:

1. Add restaurant creation modal/form
2. Add menu item creation modal/form
3. Add proper error handling
4. Add loading states
5. Add validation

This would require significant frontend development work.

## Quick Database Setup Script

Save this as `setup-owner-data.sql`:

```sql
-- Setup owner test data
USE restaurant_db;

-- Get owner ID
SET @owner_id = (SELECT id FROM user_db.users WHERE email = 'owner@fooddel.com' LIMIT 1);

-- Create restaurant
INSERT INTO restaurants (name, address, phone, cuisine_type, description, owner_id, active, rating, created_at, updated_at)
VALUES (
  'Bella Italia',
  '123 Main St, Downtown, City 12345',
  '+1-555-0100',
  'Italian',
  'Authentic Italian cuisine with fresh ingredients',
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
('Margherita Pizza', 'Classic pizza with tomato sauce, mozzarella, and fresh basil', 12.99, 'Pizza', @restaurant_id, true, 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002', NOW(), NOW()),
('Pepperoni Pizza', 'Traditional pizza with pepperoni and mozzarella', 14.99, 'Pizza', @restaurant_id, true, 'https://images.unsplash.com/photo-1628840042765-356cda07504e', NOW(), NOW()),
('Caesar Salad', 'Fresh romaine lettuce with caesar dressing and croutons', 8.99, 'Salad', @restaurant_id, true, 'https://images.unsplash.com/photo-1546793665-c74683f339c1', NOW(), NOW()),
('Spaghetti Carbonara', 'Creamy pasta with bacon, eggs, and parmesan', 14.99, 'Pasta', @restaurant_id, true, 'https://images.unsplash.com/photo-1612874742237-6526221588e3', NOW(), NOW()),
('Lasagna', 'Layered pasta with meat sauce and cheese', 15.99, 'Pasta', @restaurant_id, true, 'https://images.unsplash.com/photo-1574894709920-11b28e7367e3', NOW(), NOW()),
('Tiramisu', 'Classic Italian dessert with coffee and mascarpone', 6.99, 'Dessert', @restaurant_id, true, 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9', NOW(), NOW());

-- Verify
SELECT 'Restaurant created:' as message, id, name FROM restaurants WHERE id = @restaurant_id;
SELECT 'Menu items created:' as message, COUNT(*) as count FROM menu_items WHERE restaurant_id = @restaurant_id;
```

Run it:
```powershell
docker exec -i mysqldb mysql -uroot -proot < setup-owner-data.sql
```

## Verification Commands

```powershell
# Check if restaurant exists
docker exec -it mysqldb mysql -uroot -proot -e "
SELECT r.id, r.name, r.owner_id, u.email as owner_email 
FROM restaurant_db.restaurants r 
JOIN user_db.users u ON r.owner_id = u.id 
WHERE u.email = 'owner@fooddel.com';
"

# Check menu items
docker exec -it mysqldb mysql -uroot -proot -e "
SELECT m.id, m.name, m.price, m.category, r.name as restaurant 
FROM restaurant_db.menu_items m 
JOIN restaurant_db.restaurants r ON m.restaurant_id = r.id 
WHERE r.owner_id = (SELECT id FROM user_db.users WHERE email = 'owner@fooddel.com');
"

# Check orders for restaurant
docker exec -it mysqldb mysql -uroot -proot -e "
SELECT o.id, o.status, o.total_amount, o.created_at 
FROM order_db.orders o 
WHERE o.restaurant_id IN (
  SELECT id FROM restaurant_db.restaurants 
  WHERE owner_id = (SELECT id FROM user_db.users WHERE email = 'owner@fooddel.com')
)
ORDER BY o.created_at DESC;
"
```

## Summary

**Immediate Solution:**
1. Run the SQL script to create test restaurant and menu items
2. Owner pages will now work
3. Can view orders, manage restaurant status
4. Can proceed with testing

**Long-term Solution:**
- Implement restaurant creation form
- Implement menu item creation form
- Add proper error handling
- Add validation and user feedback

For now, use the database approach to unblock testing!
