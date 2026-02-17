# Clear All Data - Quick Instructions

## Quickest Solution (Use This First!)

Run the simple script:
```powershell
.\clear-data-simple.ps1
```

This will:
1. Start MySQL automatically
2. Wait for it to be ready
3. Clear all data

## Issue
MySQL container is not running.

## Solution

### Step 1: Start MySQL Container
```powershell
docker-compose up -d mysqldb
```

Wait 10-15 seconds for MySQL to start.

### Step 2: Verify MySQL is Running
```powershell
docker ps | Select-String mysqldb
```

Should show: `mysqldb` with status "Up"

### Step 3: Run the Clear Script
```powershell
.\clear-all-data.ps1
```

When prompted, type: `yes`

## Alternative: Manual Cleanup

If the script still fails, run SQL directly:

```powershell
# Connect to MySQL
docker exec -it mysqldb mysql -uroot -proot

# Then run these commands:
USE delivery_db;
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE agent_locations;
TRUNCATE TABLE agent_performance;
TRUNCATE TABLE agent_ratings;
TRUNCATE TABLE agent_schedules;
TRUNCATE TABLE deliveries;
TRUNCATE TABLE delivery_agents;
SET FOREIGN_KEY_CHECKS = 1;

USE order_db;
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE order_items;
TRUNCATE TABLE orders;
SET FOREIGN_KEY_CHECKS = 1;

USE payment_db;
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE payments;
SET FOREIGN_KEY_CHECKS = 1;

USE restaurant_db;
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE menu_items;
TRUNCATE TABLE restaurants;
SET FOREIGN_KEY_CHECKS = 1;

# Exit MySQL
exit
```

## Or Use SQL File Directly

```powershell
# Make sure MySQL is running first
docker-compose up -d mysqldb

# Wait a bit
Start-Sleep -Seconds 10

# Run the SQL file
Get-Content clear-all-data.sql | docker exec -i mysqldb mysql -uroot -proot
```

## Verify Cleanup

```powershell
docker exec -it mysqldb mysql -uroot -proot -e "
SELECT 'Deliveries' as table_name, COUNT(*) as count FROM delivery_db.deliveries
UNION ALL SELECT 'Orders', COUNT(*) FROM order_db.orders
UNION ALL SELECT 'Restaurants', COUNT(*) FROM restaurant_db.restaurants
UNION ALL SELECT 'Menu Items', COUNT(*) FROM restaurant_db.menu_items
UNION ALL SELECT 'Users', COUNT(*) FROM user_db.users;
"
```

All counts should be 0 except Users.

## After Cleanup

Your database is now clean! You can:

1. **Setup fresh test data:**
   ```powershell
   .\setup-owner-data.ps1
   ```

2. **Start testing with clean slate**

## Troubleshooting

### MySQL won't start
```powershell
# Check logs
docker-compose logs mysqldb

# Restart MySQL
docker-compose restart mysqldb

# Or recreate
docker-compose down mysqldb
docker-compose up -d mysqldb
```

### Permission denied
```powershell
# Run PowerShell as Administrator
```

### Container exists but not running
```powershell
# Remove and recreate
docker-compose down
docker-compose up -d mysqldb
```
