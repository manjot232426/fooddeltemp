# Quick Start Commands

## Fresh Start (Recommended)

Run these commands in order:

```powershell
# 1. Start all services
docker-compose up -d

# 2. Wait for services to start (60 seconds)
Start-Sleep -Seconds 60

# 3. Clear old data
.\clear-data-simple.ps1

# 4. Setup fresh restaurant data
.\setup-owner-simple.ps1

# 5. Open the app
# http://localhost:3000
```

## Test Accounts

| Role | Email | Password |
|------|-------|----------|
| Customer | customer@fooddel.com | password |
| Owner | owner@fooddel.com | password |
| Agent | agent@fooddel.com | password |
| Admin | admin@fooddel.com | password |

## Verify Everything is Working

### 1. Check Eureka (Service Registry)
Open: http://localhost:8761

Should see these services:
- USER-SERVICE
- RESTAURANT-SERVICE
- ORDER-SERVICE
- DELIVERY-SERVICE
- PAYMENT-SERVICE
- NOTIFICATION-SERVICE

### 2. Check Frontend
Open: http://localhost:3000

Should see the login page.

### 3. Test Login
- Email: owner@fooddel.com
- Password: password

### 4. Test Owner Pages
After login, navigate to:
- `/owner/restaurants` - Should show "Bella Italia"
- `/owner/menu` - Should show 12 menu items
- `/owner/orders` - Should load without errors (empty list is OK)

## If Something Goes Wrong

### Services not showing in Eureka
```powershell
# Restart all services
docker-compose restart

# Wait 60 seconds
Start-Sleep -Seconds 60

# Check again: http://localhost:8761
```

### Owner pages keep loading
```powershell
# Setup restaurant data
.\setup-owner-simple.ps1
```

### CORS errors in browser console
```powershell
# Restart gateway and delivery service
docker-compose restart api-gateway delivery-service

# Wait 30 seconds
Start-Sleep -Seconds 30
```

### Login fails (503 error)
```powershell
# Restart user service
docker-compose restart user-service

# Wait 30 seconds
Start-Sleep -Seconds 30
```

## View Logs

```powershell
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f user-service
docker-compose logs -f api-gateway
docker-compose logs -f delivery-service
docker-compose logs -f restaurant-service
docker-compose logs -f order-service
docker-compose logs -f payment-service
```

## Stop Everything

```powershell
docker-compose down
```

## Nuclear Reset (If Everything is Broken)

```powershell
# Stop and remove everything
docker-compose down -v

# Start fresh
docker-compose up -d

# Wait for services
Start-Sleep -Seconds 60

# Setup data
.\clear-data-simple.ps1
.\setup-owner-simple.ps1

# Test: http://localhost:3000
```

## Manual Testing Flow

### 1. Customer Flow (Create Order)
1. Login as: customer@fooddel.com
2. Browse restaurants
3. Select "Bella Italia"
4. Add items to cart
5. Checkout
6. Complete payment

### 2. Owner Flow (Confirm Order)
1. Login as: owner@fooddel.com
2. Go to Orders page
3. See new order
4. Confirm order → Status: CONFIRMED
5. Mark as Preparing → Status: PREPARING
6. Mark as Ready → Status: READY

### 3. Agent Flow (Deliver Order)
1. Login as: agent@fooddel.com
2. Go to Queue page
3. See available deliveries
4. Accept delivery
5. Go to Active page
6. Mark as Picked Up
7. Mark as Delivered

### 4. Admin Flow (Monitor System)
1. Login as: admin@fooddel.com
2. View all orders
3. View all restaurants
4. View all users
5. Manage campaigns

## Useful URLs

- Frontend: http://localhost:3000
- API Gateway: http://localhost:8080
- Eureka Dashboard: http://localhost:8761
- User Service: http://localhost:8081
- Restaurant Service: http://localhost:8082
- Order Service: http://localhost:8083
- Delivery Service: http://localhost:8084
- Payment Service: http://localhost:8085
- Notification Service: http://localhost:8086

## Database Access

```powershell
# Connect to MySQL
docker exec -it mysqldb mysql -uroot -proot

# Show databases
SHOW DATABASES;

# Use a database
USE restaurant_db;

# Show tables
SHOW TABLES;

# Query data
SELECT * FROM restaurants;
SELECT * FROM menu_items;

# Exit
exit
```

## Common Issues & Quick Fixes

| Issue | Quick Fix |
|-------|-----------|
| Services not in Eureka | `docker-compose restart` + wait 60s |
| Owner pages loading | `.\setup-owner-simple.ps1` |
| CORS errors | `docker-compose restart api-gateway delivery-service` |
| Login fails | `docker-compose restart user-service` |
| Port already in use | `docker-compose down` then `docker-compose up -d` |
| MySQL not responding | `docker-compose restart mysqldb` + wait 15s |

