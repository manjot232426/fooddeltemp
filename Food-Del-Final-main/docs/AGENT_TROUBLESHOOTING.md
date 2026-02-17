# Agent Integration Troubleshooting Guide

## Issue Fixed: `agentId is undefined`

### Problem
The frontend was using `user.id` but the backend returns `user.userId` in the AuthResponse.

### Solution
Updated all agent pages to use `user.userId`:
- ✅ AgentDashboard.jsx
- ✅ AgentQueue.jsx
- ✅ AgentActive.jsx
- ✅ AgentEarnings.jsx
- ✅ AgentHistory.jsx

## Current Issue: 503 Service Unavailable

### Error
```
GET http://localhost:8080/api/agents/{agentId}/earnings 503 (Service Unavailable)
```

### Cause
The API Gateway is returning 503, which means:
1. The delivery-service is not running, OR
2. The delivery-service is not registered with Eureka, OR
3. The delivery-service is running but unhealthy

### Solution Steps

#### 1. Check if Delivery Service is Running

**Windows PowerShell:**
```powershell
# Check if Java process is running
Get-Process | Where-Object {$_.ProcessName -like "*java*"}

# Check if port 8085 is in use (delivery service port)
netstat -ano | findstr :8085
```

**If not running, start it:**
```powershell
cd delivery-service
mvn spring-boot:run
```

#### 2. Check Eureka Dashboard

Open: http://localhost:8761

Look for `DELIVERY-SERVICE` in the registered instances. If it's not there:

**Check delivery-service application.yml:**
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka/  # For Docker
      # OR
      defaultZone: http://localhost:8761/eureka/      # For local
```

#### 3. Check API Gateway Routes

The API Gateway needs to route `/api/agents/**` to the delivery service.

**Check api-gateway application.yml:**
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: delivery-service
          uri: lb://DELIVERY-SERVICE
          predicates:
            - Path=/api/agents/**, /api/deliveries/**
```

#### 4. Verify Database Connection

The delivery service needs MySQL running:

```powershell
# Check if MySQL is running on port 3306 or 3307
netstat -ano | findstr :3306
netstat -ano | findstr :3307
```

**Start MySQL if needed:**
```powershell
# If using Docker
docker-compose up -d mysqldb

# If using local MySQL
net start MySQL80
```

#### 5. Check Delivery Service Logs

Look for errors in the delivery service console:
- Database connection errors
- Eureka registration errors
- Port binding errors

Common errors:
```
Error creating bean with name 'dataSource'
→ MySQL not running or wrong credentials

Could not register with Eureka
→ Eureka server not running

Port 8085 already in use
→ Another instance is running
```

## Quick Start All Services

### Option 1: Docker Compose (Recommended)
```powershell
# Start all infrastructure and services
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f delivery-service
```

### Option 2: Manual Start (Development)

**Terminal 1 - Infrastructure:**
```powershell
# Start MySQL
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name mysql mysql:8.0

# Start Kafka & Zookeeper
docker-compose up -d zookeeper kafka
```

**Terminal 2 - Eureka:**
```powershell
cd eureka-server
mvn spring-boot:run
```

**Terminal 3 - API Gateway:**
```powershell
cd api-gateway
mvn spring-boot:run
```

**Terminal 4 - User Service:**
```powershell
cd user-service
mvn spring-boot:run
```

**Terminal 5 - Delivery Service:**
```powershell
cd delivery-service
mvn spring-boot:run
```

Wait 30-60 seconds for services to register with Eureka.

## Verify Everything is Working

### 1. Check Eureka Dashboard
http://localhost:8761

Should show:
- API-GATEWAY
- USER-SERVICE
- DELIVERY-SERVICE
- (other services)

### 2. Test Delivery Service Directly
```powershell
# Test health endpoint (if available)
curl http://localhost:8085/actuator/health

# Test agents endpoint directly
curl http://localhost:8085/agents
```

### 3. Test Through API Gateway
```powershell
# Login first to get token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"agent@fooddel.com","password":"password"}'

# Use the token to test agents endpoint
curl http://localhost:8080/api/agents/1/earnings \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Create Test Agent User

If you don't have an agent user in the database:

```sql
-- Connect to MySQL
mysql -u root -p

USE user_db;

-- Create agent user
INSERT INTO users (name, email, password, role, created_at, updated_at)
VALUES (
  'Test Agent',
  'agent@fooddel.com',
  '$2a$10$YourBcryptHashedPasswordHere',  -- Use bcrypt hash
  'AGENT',
  NOW(),
  NOW()
);

-- Get the user ID
SELECT id, name, email, role FROM users WHERE email = 'agent@fooddel.com';
```

Or use the DataSeeder if available in the user-service.

## Common Issues & Solutions

### Issue: "Cannot connect to MySQL"
**Solution:** 
- Check MySQL is running: `docker ps` or `net start MySQL80`
- Check connection string in application.yml
- Verify credentials (root/root)

### Issue: "Eureka server not available"
**Solution:**
- Start eureka-server first
- Wait for it to fully start (check http://localhost:8761)
- Then start other services

### Issue: "Port already in use"
**Solution:**
```powershell
# Find process using port 8085
netstat -ano | findstr :8085

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

### Issue: "No active deliveries found"
**Solution:**
This is expected if there are no deliveries in the database. You need to:
1. Create test orders
2. Assign them to the agent
3. Then they'll show up in the agent dashboard

## Next Steps After Services are Running

1. Login as agent user
2. Dashboard should load without errors
3. Earnings should show 0 (if no deliveries yet)
4. Create test deliveries to see real data

## Need Help?

Check the logs:
- Eureka: http://localhost:8761
- Delivery Service console output
- API Gateway console output
- Browser console (F12)
- Network tab in browser DevTools
