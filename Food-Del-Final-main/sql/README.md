# SQL Scripts

Database scripts for the Food Delivery System.

## Setup Scripts

### `seed-users.sql`
Seeds initial user accounts for testing.
```sql
-- Creates test accounts:
-- customer@fooddel.com
-- owner@fooddel.com
-- agent@fooddel.com
-- admin@fooddel.com
```

Usage:
```powershell
docker exec -i mysqldb mysql -uroot -proot user_db < sql/seed-users.sql
```

### `setup-owner-data.sql`
Creates test restaurant and menu data.
```sql
-- Creates:
-- - Restaurant for owner
-- - Menu items
-- - Categories
```

Usage:
```powershell
docker exec -i mysqldb mysql -uroot -proot restaurant_db < sql/setup-owner-data.sql
```

## Test Data Scripts

### `create-test-delivery.sql`
Creates a test delivery record.
```sql
-- Creates delivery with:
-- - Order ID
-- - Agent assignment
-- - Pickup/delivery addresses
```

Usage:
```powershell
docker exec -i mysqldb mysql -uroot -proot delivery_db < sql/create-test-delivery.sql
```

### `create-assigned-delivery.sql`
Creates a delivery assigned to an agent.
```sql
-- Creates delivery in ASSIGNED status
```

Usage:
```powershell
docker exec -i mysqldb mysql -uroot -proot delivery_db < sql/create-assigned-delivery.sql
```

## Data Management Scripts

### `clear-all-data.sql`
Clears all data from all databases.
```sql
-- Clears:
-- - Orders
-- - Deliveries
-- - Restaurants
-- - Menu items
-- - Payments
-- Preserves: Users
```

Usage:
```powershell
docker exec -i mysqldb mysql -uroot -proot < sql/clear-all-data.sql
```

## Database Access

### Direct MySQL Access
```powershell
# Access MySQL shell
docker exec -it mysqldb mysql -uroot -proot

# Access specific database
docker exec -it mysqldb mysql -uroot -proot user_db
docker exec -it mysqldb mysql -uroot -proot restaurant_db
docker exec -it mysqldb mysql -uroot -proot order_db
docker exec -it mysqldb mysql -uroot -proot delivery_db
docker exec -it mysqldb mysql -uroot -proot payment_db
```

### Execute SQL File
```powershell
# From file
docker exec -i mysqldb mysql -uroot -proot database_name < sql/script.sql

# From stdin
docker exec -i mysqldb mysql -uroot -proot -e "SELECT * FROM users;"
```

## Database Schema

### user_db
- `users` - User accounts and authentication
- `roles` - User roles (CUSTOMER, OWNER, AGENT, ADMIN)

### restaurant_db
- `restaurants` - Restaurant information
- `menu_items` - Menu items for restaurants
- `categories` - Menu categories

### order_db
- `orders` - Customer orders
- `order_items` - Items in each order
- `order_status_history` - Order status tracking

### delivery_db
- `deliveries` - Delivery assignments
- `delivery_agents` - Delivery agent information
- `agent_locations` - Real-time agent locations
- `agent_schedules` - Agent availability
- `agent_ratings` - Agent performance ratings

### payment_db
- `payments` - Payment transactions
- `payment_options` - Available payment methods

## Common Queries

### Check Order Status
```sql
USE order_db;
SELECT id, order_status, total_amount, created_at 
FROM orders 
ORDER BY created_at DESC 
LIMIT 10;
```

### Check Deliveries
```sql
USE delivery_db;
SELECT d.id, d.order_id, d.status, da.name as agent_name
FROM deliveries d
LEFT JOIN delivery_agents da ON d.agent_id = da.id
ORDER BY d.created_at DESC
LIMIT 10;
```

### Check Restaurants
```sql
USE restaurant_db;
SELECT r.id, r.name, COUNT(m.id) as menu_items
FROM restaurants r
LEFT JOIN menu_items m ON r.id = m.restaurant_id
GROUP BY r.id, r.name;
```

### Check Users
```sql
USE user_db;
SELECT id, email, role, created_at
FROM users
ORDER BY created_at DESC;
```

## Backup and Restore

### Backup Database
```powershell
# Backup all databases
docker exec mysqldb mysqldump -uroot -proot --all-databases > backup.sql

# Backup specific database
docker exec mysqldb mysqldump -uroot -proot user_db > user_db_backup.sql
```

### Restore Database
```powershell
# Restore from backup
docker exec -i mysqldb mysql -uroot -proot < backup.sql
```

## Troubleshooting

### Reset Database
```powershell
# Stop services
docker-compose down

# Remove volumes
docker volume rm food-del_mysql-data

# Start fresh
docker-compose up -d
```

### Check Database Connection
```powershell
docker exec mysqldb mysql -uroot -proot -e "SHOW DATABASES;"
```

### View Table Structure
```sql
USE database_name;
DESCRIBE table_name;
SHOW CREATE TABLE table_name;
```
