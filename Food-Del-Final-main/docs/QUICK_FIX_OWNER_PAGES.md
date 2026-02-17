# Quick Fix for Owner Pages - 2 Minute Solution

## Problem
- Owner Orders page keeps loading forever
- Can't add restaurants
- Can't add menu items

## Root Cause
Owner pages expect restaurant data to exist, but there's no UI to create it yet.

## Solution: Create Test Data

### Option 1: Run PowerShell Script (Easiest)

```powershell
# Run this command in the project root:
.\setup-owner-data.ps1
```

This will:
- ✅ Create "Bella Italia" restaurant
- ✅ Add 12 menu items (pizzas, pastas, salads, desserts)
- ✅ Link to owner account
- ✅ Verify everything worked

### Option 2: Run SQL Directly

```powershell
# Run this command:
Get-Content setup-owner-data.sql | docker exec -i mysqldb mysql -uroot -proot
```

### Option 3: Manual SQL

```powershell
# Connect to MySQL
docker exec -it mysqldb mysql -uroot -proot

# Then paste this:
USE restaurant_db;

SET @owner_id = (SELECT id FROM user_db.users WHERE email = 'owner@fooddel.com' LIMIT 1);

INSERT INTO restaurants (name, address, phone, cuisine_type, description, owner_id, active, rating, created_at, updated_at)
VALUES ('Bella Italia', '123 Main St, Downtown', '+1-555-0100', 'Italian', 'Authentic Italian cuisine', @owner_id, true, 4.5, NOW(), NOW());

SET @restaurant_id = LAST_INSERT_ID();

INSERT INTO menu_items (name, description, price, category, restaurant_id, available, created_at, updated_at)
VALUES 
('Margherita Pizza', 'Classic pizza', 12.99, 'Pizza', @restaurant_id, true, NOW(), NOW()),
('Caesar Salad', 'Fresh salad', 8.99, 'Salad', @restaurant_id, true, NOW(), NOW()),
('Spaghetti Carbonara', 'Creamy pasta', 14.99, 'Pasta', @restaurant_id, true, NOW(), NOW());
```

## After Running the Fix

### Test Owner Pages

1. **Login as Owner**
   ```
   Email: owner@fooddel.com
   Password: password
   ```

2. **Go to Restaurants Page**
   - Should see "Bella Italia"
   - Can toggle open/closed status
   - Shows stats

3. **Go to Orders Page**
   - Should load successfully (no more infinite loading!)
   - Will show "No orders" until customers place orders

4. **Go to Menu Page**
   - Should show 12 menu items
   - Can view items by category

## Create Test Order

Now that restaurant exists, create an order:

1. **Logout and login as customer**
   ```
   Email: customer@fooddel.com
   Password: password
   ```

2. **Browse Restaurants**
   - Should see "Bella Italia"
   - Click to view menu

3. **Add Items to Cart**
   - Add Margherita Pizza
   - Add Caesar Salad
   - Click cart icon

4. **Checkout**
   - Enter delivery address
   - Place order

5. **Login as Owner Again**
   - Go to Orders page
   - Should see the new order!
   - Can change status: PENDING → CONFIRMED → PREPARING → READY

## Verify Everything Works

```powershell
# Check restaurant exists
docker exec -it mysqldb mysql -uroot -proot -e "
SELECT r.id, r.name, COUNT(m.id) as menu_items 
FROM restaurant_db.restaurants r 
LEFT JOIN restaurant_db.menu_items m ON r.id = m.restaurant_id 
WHERE r.owner_id = (SELECT id FROM user_db.users WHERE email = 'owner@fooddel.com')
GROUP BY r.id, r.name;
"

# Should show:
# id | name          | menu_items
# 1  | Bella Italia  | 12
```

## Troubleshooting

### Script fails with "owner not found"
```powershell
# Check if owner user exists
docker exec -it mysqldb mysql -uroot -proot -e "
SELECT id, name, email, role FROM user_db.users WHERE email = 'owner@fooddel.com';
"

# If no owner exists, create one:
docker exec -it mysqldb mysql -uroot -proot -e "
INSERT INTO user_db.users (name, email, password, role, created_at, updated_at)
VALUES ('Test Owner', 'owner@fooddel.com', '\$2a\$10\$YourHashedPassword', 'OWNER', NOW(), NOW());
"
```

### Pages still loading
1. Hard refresh browser (Ctrl+Shift+R)
2. Clear localStorage: Open console (F12) → `localStorage.clear()`
3. Login again

### No orders showing
- Orders will only show after customers place orders
- Create a test order as customer first

## Summary

**Before Fix:**
- ❌ Owner Orders page: Infinite loading
- ❌ Can't add restaurants
- ❌ Can't add menu items

**After Fix:**
- ✅ Owner Orders page: Loads successfully
- ✅ Restaurant exists: "Bella Italia"
- ✅ Menu items exist: 12 items
- ✅ Can manage orders
- ✅ Can toggle restaurant status

**Time to Fix:** 2 minutes

**Command to Run:**
```powershell
.\setup-owner-data.ps1
```

Done! 🎉
