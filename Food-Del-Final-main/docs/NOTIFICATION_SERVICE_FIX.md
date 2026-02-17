# Notification Service Kafka Deserialization Fix

## Status: ✅ Code Changes Complete - Awaiting Docker Restart

---

## Problem Summary

The Notification Service was experiencing Kafka deserialization errors:
```
java.lang.ClassNotFoundException: com.fooddel.order.dto.OrderEvent
```

### Root Causes:
1. **Package Mismatch**: Producer sends `com.fooddel.order.dto.OrderEvent`, consumer expects `com.fooddel.notification.dto.OrderEvent`
2. **Field Name Mismatch**: Producer uses `customerId`, consumer used `userId`
3. **Type Mismatch**: Producers use enums, consumer needs String representation
4. **Missing DTOs**: DeliveryStatusEvent didn't exist in notification service

---

## Fixes Implemented

### 1. Kafka Configuration Update ✅

**File**: `notification-service/src/main/resources/application.yml`

Added properties to ignore type headers and trust all packages:
```yaml
spring:
  kafka:
    consumer:
      properties:
        spring.json.trusted.packages: "*"
        spring.json.use.type.headers: false  # ← KEY FIX
        spring.json.value.default.type: com.fooddel.notification.dto.OrderEvent
```

This tells Kafka to deserialize based on JSON structure, not class names.

### 2. OrderEvent DTO Alignment ✅

**File**: `notification-service/src/main/java/com/fooddel/notification/dto/OrderEvent.java`

**Changes**:
- ✅ Changed `userId` → `customerId` to match Order Service
- ✅ Added `deliveryAddress` field
- ✅ Removed `timestamp` field (not sent by producer)
- ✅ Kept `status` as String (handles enum serialization)

**Before**:
```java
private Long userId;
private LocalDateTime timestamp;
```

**After**:
```java
private Long customerId;  // Matches Order Service
private String deliveryAddress;  // Added field
```

### 3. PaymentEvent DTO Update ✅

**File**: `notification-service/src/main/java/com/fooddel/notification/dto/PaymentEvent.java`

**Changes**:
- ✅ Changed `status` to String (was already String, but removed timestamp)
- ✅ Removed `timestamp` field

### 4. DeliveryStatusEvent DTO Created ✅

**File**: `notification-service/src/main/java/com/fooddel/notification/dto/DeliveryStatusEvent.java`

Created new DTO to match Delivery Service events:
```java
public class DeliveryStatusEvent {
    private Long deliveryId;
    private Long orderId;
    private Long agentId;
    private String status;
    private String eventType;
}
```

### 5. NotificationService Update ✅

**File**: `notification-service/src/main/java/com/fooddel/notification/service/NotificationService.java`

**Changes**:
- ✅ Updated `sendOrderNotification()` to use `getCustomerId()` instead of `getUserId()`

---

## Testing Required

### Step 1: Restart Docker Desktop
Docker Desktop is currently experiencing API errors. You need to:
1. Close Docker Desktop completely
2. Restart Docker Desktop
3. Wait for it to fully start

### Step 2: Rebuild Notification Service
```powershell
docker-compose build notification-service
docker-compose up -d notification-service
```

### Step 3: Monitor Logs
```powershell
docker logs -f notification-service
```

Look for:
- ✅ No more ClassNotFoundException errors
- ✅ Successfully consuming messages from Kafka topics
- ✅ Notification messages being logged

### Step 4: Test End-to-End Flow

**Test Order Flow**:
```powershell
# Create an order (triggers OrderEvent)
Invoke-RestMethod -Uri "http://localhost:8080/api/orders" -Method Post -ContentType "application/json" -Body '{"customerId":1,"restaurantId":1,"items":[{"menuItemId":1,"quantity":2}],"deliveryAddress":"123 Main St"}'
```

**Expected in notification-service logs**:
```
📧 Sending order notification to user: 1 - Order 1 is now PENDING
Notification message: Your order #1 has been placed successfully! Total: $25.98
✅ Notification sent successfully to user: 1
```

**Test Payment Flow**:
```powershell
# Create a payment (triggers PaymentEvent)
Invoke-RestMethod -Uri "http://localhost:8084/api/payments" -Method Post -ContentType "application/json" -Body '{"orderId":1,"userId":1,"amount":25.98,"paymentMethod":"CREDIT_CARD"}'
```

**Expected in notification-service logs**:
```
💳 Sending payment notification to user: 1 - Payment 1 is SUCCESS
Notification message: Payment of $25.98 for order #1 completed successfully!
✅ Notification sent successfully to user: 1
```

---

## Summary of All Fixes

| Issue | Status | Fix Applied |
|-------|--------|-------------|
| API Gateway 403 | ✅ FIXED | Removed path rewriting for services expecting /api prefix |
| Payment Service 500 | ✅ FIXED | Created DTO, added DataSeeder, updated service logic |
| Notification Kafka Errors | ✅ CODE COMPLETE | Updated DTOs, added Kafka config, awaiting rebuild |

---

## Next Steps

1. **Restart Docker Desktop** (user action required)
2. **Rebuild notification-service**: `docker-compose build notification-service`
3. **Start notification-service**: `docker-compose up -d notification-service`
4. **Test all three services** through API Gateway
5. **Monitor Kafka event flow** in notification-service logs

---

## Architecture Notes

### Current Approach: JSON-Based Deserialization
- ✅ Quick to implement
- ✅ No shared libraries needed
- ✅ Services remain loosely coupled
- ⚠️ Requires manual field alignment
- ⚠️ No compile-time validation

### Future Improvement: Shared Events Library
For production, consider creating a `common-events` module:
```
food-delivery-system/
├── common-events/          ← Shared event DTOs
│   └── src/main/java/com/fooddel/events/
│       ├── OrderEvent.java
│       ├── PaymentEvent.java
│       └── DeliveryEvent.java
```

**Benefits**:
- Single source of truth
- Compile-time validation
- Easier to maintain
- Version control for schemas

**Trade-offs**:
- Adds coupling between services
- Requires rebuilding all services on changes
- Goes against pure microservices principles
