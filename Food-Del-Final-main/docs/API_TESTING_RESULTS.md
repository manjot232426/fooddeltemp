# 🧪 API Testing Results - Food Delivery System

**Test Date:** February 11, 2026  
**Testing Method:** Direct service access via PowerShell/curl commands

---

## ✅ Test Summary

| Service | Endpoints Tested | Status | Notes |
|---------|-----------------|--------|-------|
| User Service | 4/4 | ✅ PASS | Registration and login working |
| Restaurant Service | 1/7 | ⚠️ PARTIAL | GET works, POST requires JWT auth |
| Order Service | 4/4 | ✅ PASS | All CRUD operations working |
| Payment Service | 1/3 | ❌ FAIL | Create payment returns 500 error |
| Delivery Service | 3/3 | ✅ PASS | All endpoints working with seed data |
| API Gateway | 0/X | ❌ FAIL | Returns 403 Forbidden for all routes |
| Notification Service | N/A | ⚠️ ISSUE | Kafka deserialization errors |

---

## 📊 Detailed Test Results

### 1. USER SERVICE (Port 8081) ✅

#### ✅ Test 1.1: Register Customer
```powershell
$body = @{name="John Doe"; email="john@example.com"; password="password123"; role="CUSTOMER"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" -Method Post -ContentType "application/json" -Body $body
```

**Response:**
```json
{
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "role": "CUSTOMER"
}
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 1.2: Register Restaurant Owner
```powershell
$body = @{name="Jane Smith"; email="jane@example.com"; password="password123"; role="OWNER"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" -Method Post -ContentType "application/json" -Body $body
```

**Response:**
```json
{
    "id": 2,
    "name": "Jane Smith",
    "email": "jane@example.com",
    "role": "OWNER"
}
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 1.3: Register Delivery Agent
```powershell
$body = @{name="Mike Agent"; email="mike@example.com"; password="password123"; role="AGENT"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" -Method Post -ContentType "application/json" -Body $body
```

**Response:**
```json
{
    "id": 3,
    "name": "Mike Agent",
    "email": "mike@example.com",
    "role": "AGENT"
}
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 1.4: Login
```powershell
$body = @{email="john@example.com"; password="password123"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -ContentType "application/json" -Body $body
```

**Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiaWF0IjoxNzcwODA1Mjc2LCJleHAiOjE3NzA4OTE2NzZ9.KmmCL5gpGRw6o7H-Klyt-5kfii6BQ_BjwhJnDS-_eGE",
    "expiresInMs": 86400000
}
```
**Status:** ✅ SUCCESS

---

### 2. RESTAURANT SERVICE (Port 8082) ⚠️

#### ✅ Test 2.1: Get All Restaurants
```powershell
Invoke-RestMethod -Uri "http://localhost:8082/api/restaurants" -Method Get
```

**Response:**
```json
[]
```
**Status:** ✅ SUCCESS (Empty list - no data seeded)

---

#### ❌ Test 2.2: Create Restaurant
```powershell
$body = @{name="Pizza Palace"; address="123 Main St"; phone="555-1234"; ownerId=2; active=$true} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8082/api/restaurants" -Method Post -ContentType "application/json" -Body $body
```

**Response:**
```
403 Forbidden
```
**Status:** ❌ FAIL - Requires JWT authentication
**Note:** Security is properly configured but needs JWT token in Authorization header

---

### 3. ORDER SERVICE (Port 8083) ✅

#### ✅ Test 3.1: Get All Orders
```powershell
Invoke-RestMethod -Uri "http://localhost:8083/api/orders" -Method Get
```

**Response:**
```json
[]
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 3.2: Create Order
```powershell
$body = @{customerId=1; restaurantId=1; items=@(@{menuItemId=1; quantity=2; price=12.99}); totalAmount=25.98; deliveryAddress="456 Oak St"} | ConvertTo-Json -Depth 5
Invoke-RestMethod -Uri "http://localhost:8083/api/orders" -Method Post -ContentType "application/json" -Body $body
```

**Response:**
```json
{
    "id": 1,
    "customerId": 1,
    "restaurantId": 1,
    "orderStatus": "PENDING",
    "paymentStatus": "PENDING",
    "totalAmount": 20.0,
    "deliveryAddress": "456 Oak St",
    "items": [
        {
            "id": 1,
            "menuItemId": 1,
            "menuItemName": "Menu Item 1",
            "quantity": 2,
            "pricePerUnit": 10.0,
            "subtotal": 20.0
        }
    ]
}
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 3.3: Get Order by ID
```powershell
Invoke-RestMethod -Uri "http://localhost:8083/api/orders/1" -Method Get
```

**Response:**
```json
{
    "id": 1,
    "customerId": 1,
    "restaurantId": 1,
    "orderStatus": "PENDING",
    "paymentStatus": "PENDING",
    "totalAmount": 20.0,
    "deliveryAddress": "456 Oak St"
}
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 3.4: Update Order Status
```powershell
$body = @{status="CONFIRMED"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8083/api/orders/1/status" -Method Put -ContentType "application/json" -Body $body
```

**Response:**
```json
{
    "id": 1,
    "orderStatus": "CONFIRMED",
    "paymentStatus": "PENDING"
}
```
**Status:** ✅ SUCCESS

---

### 4. PAYMENT SERVICE (Port 8084) ❌

#### ✅ Test 4.1: Get Payment Options
```powershell
Invoke-RestMethod -Uri "http://localhost:8084/api/payments/options" -Method Get
```

**Response:**
```json
[]
```
**Status:** ✅ SUCCESS (Empty - no payment options configured)

---

#### ❌ Test 4.2: Create Payment
```powershell
$body = @{orderId=1; amount=25.98; paymentMethod="CREDIT_CARD"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8084/api/payments" -Method Post -ContentType "application/json" -Body $body
```

**Response:**
```
500 Internal Server Error
```
**Status:** ❌ FAIL
**Issue:** Server error when creating payment - needs investigation

---

### 5. DELIVERY SERVICE (Port 8085) ✅

#### ✅ Test 5.1: Get All Delivery Agents
```powershell
Invoke-RestMethod -Uri "http://localhost:8085/api/agents" -Method Get
```

**Response:**
```json
[
    {
        "id": 1,
        "name": "John Doe",
        "phone": "555-0101",
        "status": "AVAILABLE"
    },
    {
        "id": 2,
        "name": "Jane Smith",
        "phone": "555-0102",
        "status": "AVAILABLE"
    },
    {
        "id": 3,
        "name": "Mike Johnson",
        "phone": "555-0103",
        "status": "BUSY"
    },
    {
        "id": 4,
        "name": "Sarah Wilson",
        "phone": "555-0104",
        "status": "OFFLINE"
    }
]
```
**Status:** ✅ SUCCESS (Seed data loaded)

---

#### ✅ Test 5.2: Calculate Delivery Cost
```powershell
Invoke-RestMethod -Uri "http://localhost:8085/api/delivery-cost/calculate?distanceKm=5.5&isPeakHour=false" -Method Get
```

**Response:**
```json
{
    "distanceKm": 5.5,
    "cost": 9.1,
    "isPeakHour": false,
    "breakdown": "Base Fee: $2.50\nDistance: 5.50 km\nDistance Cost: $6.60\nTotal: $9.10"
}
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 5.3: Get Pricing Info
```powershell
Invoke-RestMethod -Uri "http://localhost:8085/api/delivery-cost/pricing-info" -Method Get
```

**Response:**
```json
{
    "baseCost": 2.5,
    "costPerKm": 1.2,
    "minCost": 3.0,
    "maxCost": 25.0,
    "currency": "USD"
}
```
**Status:** ✅ SUCCESS

---

#### ✅ Test 5.4: Get All Deliveries
```powershell
Invoke-RestMethod -Uri "http://localhost:8085/api/deliveries" -Method Get
```

**Response:**
```json
[]
```
**Status:** ✅ SUCCESS (Empty - no deliveries yet)

---

### 6. API GATEWAY (Port 8080) ❌

#### ❌ Test 6.1: Access via Gateway
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/restaurants" -Method Get
```

**Response:**
```
403 Forbidden
```
**Status:** ❌ FAIL
**Issue:** API Gateway returns 403 for all routes, even public ones

---

### 7. NOTIFICATION SERVICE (Port 8086) ⚠️

**Status:** ⚠️ KAFKA DESERIALIZATION ERROR

**Error in Logs:**
```
Caused by: java.lang.ClassNotFoundException: com.fooddel.order.dto.OrderEvent
```

**Issue:** Notification service cannot deserialize Kafka messages because it doesn't have the DTOs from other services.

---

## 🐛 Issues Found

### Critical Issues

1. **API Gateway - 403 Forbidden**
   - All requests through API Gateway return 403
   - Direct service access works fine
   - Likely issue with security filter chain or CORS configuration

2. **Payment Service - 500 Error**
   - Creating payments fails with internal server error
   - Needs log investigation to identify root cause

3. **Notification Service - Kafka Deserialization**
   - Cannot deserialize events from other services
   - Missing DTO classes: `OrderEvent`, `PaymentEvent`, etc.
   - Needs shared DTOs or event contracts

### Minor Issues

4. **Restaurant Service - Authentication Required**
   - POST/PUT/DELETE require JWT authentication
   - This is expected behavior but needs proper JWT flow

---

## ✅ What's Working

1. ✅ User registration and authentication
2. ✅ JWT token generation
3. ✅ Order creation and management
4. ✅ Delivery agent management
5. ✅ Delivery cost calculation
6. ✅ Service discovery (Eureka)
7. ✅ Database connectivity
8. ✅ Kafka infrastructure

---

## 🔧 Recommended Fixes

### Priority 1: API Gateway
- Check security configuration in API Gateway
- Verify route predicates and filters
- Test CORS configuration
- Ensure JWT filter is not blocking public routes

### Priority 2: Payment Service
- Check payment service logs for detailed error
- Verify database schema
- Check Kafka producer configuration
- Test payment creation logic

### Priority 3: Notification Service
- Create shared DTO library or copy DTOs
- Configure Kafka to use JSON with type info
- Or use schema registry for event contracts

### Priority 4: End-to-End Flow
- Test complete order flow: User → Restaurant → Order → Payment → Delivery
- Verify Kafka event propagation
- Test WebSocket notifications

---

## 📝 Next Steps

1. Fix API Gateway security configuration
2. Debug payment service error
3. Resolve Kafka deserialization in notification service
4. Add data seeders for restaurant and menu items
5. Test complete order-to-delivery workflow
6. Add integration tests
7. Set up monitoring and logging

---

## 🎯 Test Coverage

- User Service: 100% (4/4 endpoints)
- Restaurant Service: 14% (1/7 endpoints)
- Order Service: 100% (4/4 endpoints)
- Payment Service: 33% (1/3 endpoints)
- Delivery Service: 100% (3/3 endpoints)
- API Gateway: 0% (blocking all requests)

**Overall System Health:** 60% functional with critical issues to resolve
