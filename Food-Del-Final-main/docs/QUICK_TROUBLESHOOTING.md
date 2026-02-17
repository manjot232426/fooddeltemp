# Quick Troubleshooting Guide

## Problem: PowerShell Script Errors

### Symptom
```
Missing expression after ','
Unexpected token 'r.id' in expression
```

### Cause
PowerShell parsing issues with multi-line SQL queries.

### Solution
Use the simple script instead:
```powershell
# For clearing data
.\clear-data-simple.ps1

# For setting up owner data
.\setup-owner-simple.ps1
```

Or run manually:
```powershell
# Clear data
docker-compose up -d mysqldb
Start-Sleep -Seconds 15
Get-Content clear-all-data.sql | docker exec -i mysqldb mysql -uroot -proot

# Setup owner data
Get-Content setup-owner-data.sql | docker exec -i mysqldb mysql -uroot -proot
```

---

## Problem: MySQL Container Not Running

### Symptom
```
Error response from daemon: container ... is not running
```

### Solution
```powershell
# Start MySQL
docker-compose up -d mysqldb

# Wait 15 seconds
Start-Sleep -Seconds 15

# Try again
.\clear-data-simple.ps1
```

---

## Problem: Docker Not Running

### Symptom
```
error during connect: ... Is the docker daemon running?
```

### Solution
1. Start Docker Desktop
2. Wait for it to fully start (green icon in system tray)
3. Try again

---

## Problem: Owner Pages Keep Loading

### Symptom
- `/owner/orders` page shows loading spinner forever
- `/owner/restaurants` page is empty

### Cause
No restaurant data exists for the owner user.

### Solution
```powershell
# First clear old data
.\clear-data-simple.ps1

# Then setup fresh restaurant data
.\setup-owner-data.ps1

# Login as owner@fooddel.com / password
```

---

## Problem: CORS Errors

### Symptom
```
Access-Control-Allow-Origin header contains multiple values
```

### Solution
Restart API Gateway and Delivery Service:
```powershell
docker-compose restart api-gateway delivery-service
```

Wait 30 seconds, then refresh browser.

---

## Problem: 503 Service Unavailable

### Symptom
```
503 Service Unavailable
```

### Cause
Backend service not running or not registered with Eureka.

### Solution
```powershell
# Check which services are running
docker-compose ps

# Start all services
docker-compose up -d

# Wait 60 seconds for Eureka registration

# Check Eureka dashboard
# Open: http://localhost:8761
```

---

## Problem: Login Fails

### Symptom
- Login button does nothing
- Console shows 503 or network errors

### Solution
```powershell
# Restart user-service
docker-compose restart user-service

# Wait 30 seconds

# Check if registered
# Open: http://localhost:8761
# Look for USER-SERVICE in the list
```

---

## Quick Commands Reference

### Start Everything
```powershell
docker-compose up -d
```

### Check Status
```powershell
docker-compose ps
```

### View Logs
```powershell
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f user-service
docker-compose logs -f api-gateway
docker-compose logs -f delivery-service
```

### Restart Service
```powershell
docker-compose restart <service-name>
```

### Stop Everything
```powershell
docker-compose down
```

### Nuclear Option (Full Reset)
```powershell
# Stop and remove everything
docker-compose down -v

# Start fresh
docker-compose up -d

# Wait 60 seconds

# Clear and setup data
.\clear-data-simple.ps1
.\setup-owner-data.ps1
```

---

## Testing Checklist

After fixing issues, test in this order:

1. **Check Eureka**: http://localhost:8761
   - Should see: USER-SERVICE, RESTAURANT-SERVICE, ORDER-SERVICE, DELIVERY-SERVICE, PAYMENT-SERVICE

2. **Test Login**: http://localhost:3000/login
   - Use: customer@fooddel.com / password

3. **Test Owner**: http://localhost:3000/login
   - Use: owner@fooddel.com / password
   - Check: /owner/restaurants (should show Bella Italia)
   - Check: /owner/orders (should load without errors)

4. **Test Agent**: http://localhost:3000/login
   - Use: agent@fooddel.com / password
   - Check: /agent/dashboard (should show stats)

---

## Still Having Issues?

1. Check Docker Desktop is running
2. Check all containers are up: `docker-compose ps`
3. Check Eureka dashboard: http://localhost:8761
4. Check browser console for errors (F12)
5. Check service logs: `docker-compose logs <service-name>`

