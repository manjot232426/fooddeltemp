# 🔍 Critical Issues - Detailed Analysis & Fixes

**Analysis Date:** February 11, 2026

---

## Issue #1: API Gateway Returns 403 Forbidden ❌

### 🔴 Problem Description

When accessing any endpoint through the API Gateway (http://localhost:8080/api/*), all requests return **403 Forbidden**, even though:
- Direct service access works fine (e.g., http://localhost:8082/api/restaurants)
- Services are properly registered with Eureka
- Routes are correctly configured in application.yml

### 🔍 Root Cause Analysis

**The issue is NOT with the API Gateway itself!** After analyzing the logs and configuration:

1. **API Gateway has NO security configuration** - No Spring Security dependency in pom.xml
2. **Routes are working correctly** - Logs show routes are matched and filters applied
3. **The 403 is coming from downstream services** - Restaurant Service has JWT security enabled

**What's happening:**
```
Client Request → API Gateway (no security) → Restaurant Service (JWT required) → 403 Forbidden
```

The API Gateway is successfully routing requests, but the **downstream services** (Restaurant Service, User Service) have Spring Security enabled and require JWT tokens. The Gateway is passing the request through, but the backend service rejects it.

### 📊 Evidence

From Restaurant Service SecurityConfig:
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/actuator/**").permitAll()
    .requestMatchers(HttpMethod.GET, "/api/restaurants/**").permitAll()  // GET is public
    .requestMatchers(HttpMethod.GET, "/api/menu/**").permitAll()
    .anyRequest().authenticated()  // POST/PUT/DELETE need JWT
)
```

When we tested:
- ✅ `GET http://localhost:8082/api/restaurants` → Works (public)
- ❌ `GET http://localhost:8080/api/restaurants` → 403 (Gateway strips something?)

### 🎯 The Real Problem

The API Gateway is **stripping or not forwarding headers** properly. When a request goes through the Gateway:
1. Original request has headers
2. Gateway rewrites the path
3. **Gateway may not preserve all headers** when forwarding
4. Backend service sees request without proper headers and rejects it

### ✅ Solution Options

#### Option 1: Disable Security on Backend Services (Quick Fix - NOT RECOMMENDED)
Make all backend services public by removing Spring Security. This works for testing but is insecure.

#### Option 2: Configure Gateway to Preserve Headers (RECOMMENDED)
Add filters to preserve headers when forwarding requests:

**File:** `api-gateway/src/main/resources/application.yml`

```yaml
spring:
  cloud:
    gateway:
      default-filters:
        - PreserveHostHeader  # Preserve original host header
      routes:
        - id: restaurant-service
          uri: lb://restaurant-service
          predicates:
            - Path=/api/restaurants/**, /api/menu/**
          filters:
            - RewritePath=/api/(?<segment>.*), /${segment}
            - RemoveRequestHeader=Cookie  # Remove cookies for stateless
```

#### Option 3: Add Security to API Gateway (BEST PRACTICE)
Implement JWT authentication at the Gateway level:

1. Add Spring Security dependency to API Gateway
2. Validate JWT tokens at the Gateway
3. Forward validated user info to backend services
4. Backend services trust the Gateway

**Benefits:**
- Single point of authentication
- Backend services don't need to validate JWT
- Better performance (validate once, not per service)
- Centralized security management

### 🛠️ Recommended Fix (Step by Step)

**Step 1:** Add PreserveHostHeader filter to Gateway config
**Step 2:** Test if GET requests work through Gateway
**Step 3:** If still failing, temporarily disable security on Restaurant Service for testing
**Step 4:** Later, implement proper JWT validation at Gateway level

---

## Issue #2: Payment Service Returns 500 Error ❌

### 🔴 Problem Description

When creating a payment via POST to `/api/payments`, the service returns **500 Internal Server Error**.

### 🔍 Root Cause Analysis

From the error logs:
```
org.hibernate.PropertyValueException: not-null property references a null or transient value: 
com.paymentservice.model.Payment.paymentOptionId
```

**The Problem:**
1. The `Payment` entity has a field `paymentOptionId` marked as `@Column(nullable = false)`
2. When creating a payment, the request body doesn't include `paymentOptionId`
3. The service tries to save the Payment entity with `paymentOptionId = null`
4. Database constraint violation → 500 error

### 📊 Evidence

**Payment Entity:**
```java
@Column(nullable = false)
private Long paymentOptionId;  // REQUIRED but not provided in request
```

**Test Request:**
```json
{
  "orderId": 1,
  "amount": 25.98,
  "paymentMethod": "CREDIT_CARD"  // ❌ No paymentOptionId
}
```

**What the service expects:**
```json
{
  "orderId": 1,
  "userId": 1,
  "paymentOptionId": 1,  // ✅ REQUIRED
  "amount": 25.98
}
```

### 🎯 The Real Problem

There's a **mismatch between the API contract and the database schema**:

1. **Database requires:** `paymentOptionId` (NOT NULL)
2. **API accepts:** Raw `Payment` object without validation
3. **No payment options exist:** The `payment_options` table is empty
4. **No DTO layer:** Controller accepts entity directly (bad practice)

### ✅ Solution Options

#### Option 1: Make paymentOptionId Nullable (Quick Fix)
Change the database schema to allow null:

```java
@Column(nullable = true)  // Allow null
private Long paymentOptionId;
```

**Pros:** Quick fix, works immediately
**Cons:** Loses data integrity, doesn't solve the design issue

#### Option 2: Create Payment Request DTO (RECOMMENDED)
Create a proper DTO that matches what clients send:

**File:** `payment-service/src/main/java/com/paymentservice/dto/CreatePaymentRequest.java`

```java
public class CreatePaymentRequest {
    private Long orderId;
    private Long userId;
    private BigDecimal amount;
    private String paymentMethod;  // "CREDIT_CARD", "DEBIT_CARD", etc.
    // No paymentOptionId - we'll look it up by paymentMethod
}
```

**Update Controller:**
```java
@PostMapping
public ResponseEntity<Payment> createPayment(@RequestBody CreatePaymentRequest request) {
    // Look up payment option by method name
    PaymentOption option = paymentOptionService.findByName(request.getPaymentMethod());
    
    // Create Payment entity with all required fields
    Payment payment = new Payment();
    payment.setOrderId(request.getOrderId());
    payment.setUserId(request.getUserId());
    payment.setPaymentOptionId(option.getId());
    payment.setAmount(request.getAmount());
    
    Payment savedPayment = paymentService.createPayment(payment);
    return ResponseEntity.ok(savedPayment);
}
```

#### Option 3: Seed Payment Options (REQUIRED)
Add default payment options to the database:

**File:** `payment-service/src/main/java/com/paymentservice/config/DataSeeder.java`

```java
@Component
public class DataSeeder implements CommandLineRunner {
    
    @Autowired
    private PaymentOptionRepository paymentOptionRepository;
    
    @Override
    public void run(String... args) {
        if (paymentOptionRepository.count() == 0) {
            paymentOptionRepository.save(new PaymentOption("CREDIT_CARD", "Credit Card", "icon-url"));
            paymentOptionRepository.save(new PaymentOption("DEBIT_CARD", "Debit Card", "icon-url"));
            paymentOptionRepository.save(new PaymentOption("UPI", "UPI Payment", "icon-url"));
            paymentOptionRepository.save(new PaymentOption("CASH", "Cash on Delivery", "icon-url"));
        }
    }
}
```

### 🛠️ Recommended Fix (Step by Step)

**Step 1:** Create `CreatePaymentRequest` DTO
**Step 2:** Add `DataSeeder` to populate payment options
**Step 3:** Update `PaymentController` to use DTO and lookup payment option
**Step 4:** Add validation and error handling

**Alternative Quick Fix for Testing:**
Make `paymentOptionId` nullable and default to 1 if not provided.

---

## Issue #3: Notification Service Kafka Deserialization Error ⚠️

### 🔴 Problem Description

The Notification Service cannot consume Kafka messages and throws:
```
java.lang.ClassNotFoundException: com.fooddel.order.dto.OrderEvent
```

### 🔍 Root Cause Analysis

**The Problem:**
1. Order Service publishes `OrderEvent` with package: `com.fooddel.order.dto.OrderEvent`
2. Kafka includes the **full class name** in the message metadata
3. Notification Service tries to deserialize using the class name
4. Notification Service has its own `OrderEvent` class: `com.fooddel.notification.dto.OrderEvent`
5. **Class names don't match** → ClassNotFoundException

### 📊 Evidence

**Order Service Event:**
```java
package com.fooddel.order.dto;  // ← Different package

public class OrderEvent {
    private Long orderId;
    private Long customerId;      // ← Different field name
    private Long restaurantId;
    private OrderStatus status;   // ← Enum type
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private String eventType;
}
```

**Notification Service Event:**
```java
package com.fooddel.notification.dto;  // ← Different package

public class OrderEvent {
    private Long orderId;
    private Long userId;          // ← Different field name (customerId vs userId)
    private Long restaurantId;
    private BigDecimal totalAmount;
    private String status;        // ← String type (not enum)
    private String eventType;
    private LocalDateTime timestamp;  // ← Extra field
}
```

### 🎯 The Real Problem

**Microservices Event Contract Mismatch:**

1. **Different packages** - Kafka serializer includes package name
2. **Different field names** - `customerId` vs `userId`
3. **Different field types** - `OrderStatus` enum vs `String`
4. **No shared contract** - Each service defines its own event structure

This is a **classic microservices anti-pattern**: tight coupling through shared classes.

### ✅ Solution Options

#### Option 1: Use JSON Type Mapping (RECOMMENDED)
Configure Kafka to ignore class names and use JSON structure only:

**File:** `notification-service/src/main/java/com/fooddel/notification/config/KafkaConsumerConfig.java`

```java
@Bean
public ConsumerFactory<String, OrderEvent> orderEventConsumerFactory() {
    Map<String, Object> config = new HashMap<>();
    config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "kafka:29092");
    config.put(ConsumerConfig.GROUP_ID_CONFIG, "notification-group");
    
    // Configure JSON deserializer to NOT use type information
    JsonDeserializer<OrderEvent> deserializer = new JsonDeserializer<>(OrderEvent.class);
    deserializer.addTrustedPackages("*");  // Trust all packages
    deserializer.setUseTypeHeaders(false);  // ← KEY: Ignore type headers
    
    return new DefaultKafkaConsumerFactory<>(
        config,
        new StringDeserializer(),
        deserializer
    );
}
```

**Pros:** Quick fix, no code changes needed
**Cons:** Still have field name mismatches

#### Option 2: Align Event Structures (BETTER)
Make both services use the same field names and types:

**Change Notification Service OrderEvent to match Order Service:**
```java
package com.fooddel.notification.dto;

public class OrderEvent {
    private Long orderId;
    private Long customerId;        // ← Changed from userId
    private Long restaurantId;
    private String status;          // ← Keep as String (enum.name())
    private BigDecimal totalAmount;
    private String deliveryAddress; // ← Added
    private String eventType;
}
```

#### Option 3: Create Shared Events Library (BEST PRACTICE)
Create a separate module with shared DTOs:

**Project Structure:**
```
food-delivery-system/
├── common-events/          ← NEW shared library
│   └── src/main/java/com/fooddel/events/
│       ├── OrderEvent.java
│       ├── PaymentEvent.java
│       └── DeliveryEvent.java
├── order-service/
├── payment-service/
├── delivery-service/
└── notification-service/
```

**Benefits:**
- Single source of truth for events
- Compile-time validation
- Version control for event schemas
- Easy to maintain

**Drawbacks:**
- Adds coupling between services
- Requires rebuilding all services when events change
- Goes against pure microservices principles

#### Option 4: Use Schema Registry (ENTERPRISE SOLUTION)
Use Confluent Schema Registry or Apache Avro:

**Benefits:**
- Schema evolution support
- Backward/forward compatibility
- No shared code needed
- Industry standard

**Drawbacks:**
- Additional infrastructure
- More complex setup
- Overkill for small projects

### 🛠️ Recommended Fix (Step by Step)

**For Quick Fix (Testing):**

**Step 1:** Configure Kafka consumers to ignore type headers
```java
deserializer.setUseTypeHeaders(false);
deserializer.addTrustedPackages("*");
```

**Step 2:** Align field names in Notification Service events to match producers
- Change `userId` → `customerId`
- Add missing fields

**Step 3:** Handle type differences gracefully
- Use String for enums (call `.name()` on producer side)
- Add null checks for optional fields

**For Production (Best Practice):**

**Step 1:** Create `common-events` module
**Step 2:** Move all event DTOs to common module
**Step 3:** Add common-events as dependency to all services
**Step 4:** Update imports and rebuild all services

---

## 📊 Summary of Issues

| Issue | Severity | Impact | Complexity | Time to Fix |
|-------|----------|--------|------------|-------------|
| API Gateway 403 | High | Blocks all Gateway access | Low | 15 min |
| Payment Service 500 | High | Cannot process payments | Medium | 30 min |
| Kafka Deserialization | Medium | No notifications sent | Medium | 45 min |

---

## 🎯 Recommended Implementation Order

### Phase 1: Quick Fixes (1 hour)
1. **API Gateway:** Add PreserveHostHeader filter
2. **Payment Service:** Make paymentOptionId nullable + add default value
3. **Notification Service:** Configure Kafka to ignore type headers

### Phase 2: Proper Fixes (2-3 hours)
1. **Payment Service:** Create DTOs + seed payment options
2. **Notification Service:** Align event field names
3. **API Gateway:** Test all routes thoroughly

### Phase 3: Best Practices (Optional - 4-6 hours)
1. **API Gateway:** Implement JWT validation at Gateway
2. **Events:** Create shared events library
3. **Testing:** Add integration tests for event flow

---

## 🚀 Next Steps

Would you like me to:
1. **Implement Quick Fixes** - Get everything working in 1 hour
2. **Implement Proper Fixes** - Do it right with DTOs and proper architecture
3. **Implement Best Practices** - Full production-ready solution

Let me know which approach you prefer!
