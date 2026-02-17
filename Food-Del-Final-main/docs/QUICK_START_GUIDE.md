# Quick Start Guide - Continue Implementation

## Current Status
- ✅ Phase 1: 80% complete (needs Docker restart)
- ⏳ Phase 2: API Gateway Security (ready to implement)
- ⏳ Phase 3: Integration Tests (ready to implement)

---

## Step 1: Restart Docker & Complete Phase 1 Testing

### 1.1 Restart Docker Desktop
```
1. Close Docker Desktop completely
2. Restart Docker Desktop
3. Wait for "Docker Desktop is running" status
```

### 1.2 Start All Services
```powershell
cd C:\Users\bhale\OneDrive\Desktop\Food-Del
docker-compose up -d
```

### 1.3 Wait for Services to Start (2-3 minutes)
```powershell
# Check all services are running
docker ps

# Should see 11 containers running
```

### 1.4 Run Complete Flow Test
```powershell
./test-complete-flow.ps1
```

**Expected Result:** All steps should pass ✅

---

## Step 2: Implement API Gateway Security (Phase 2)

### Overview
Currently, each service validates JWT independently with different secrets. We need to:
1. Move JWT validation to API Gateway
2. Use a shared JWT secret across all services
3. Backend services trust the gateway

### 2.1 Add Spring Security to API Gateway

**File:** `api-gateway/pom.xml`

Add dependency:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
```

### 2.2 Create JWT Utility Class

**File:** `api-gateway/src/main/java/com/fooddel/gateway/security/JwtUtil.java`

```java
package com.fooddel.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    
    public Claims validateToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    public String getUserIdFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.getSubject();
    }
    
    public String getRoleFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.get("role", String.class);
    }
}
```

### 2.3 Create JWT Authentication Filter

**File:** `api-gateway/src/main/java/com/fooddel/gateway/security/JwtAuthenticationFilter.java`

```java
package com.fooddel.gateway.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {
    
    private final JwtUtil jwtUtil;
    
    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Skip authentication for public endpoints
        String path = request.getPath().toString();
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }
        
        // Extract JWT token
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        
        String token = authHeader.substring(7);
        
        try {
            // Validate token
            String userId = jwtUtil.getUserIdFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);
            
            // Add user info to headers for downstream services
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Role", role)
                    .build();
            
            return chain.filter(exchange.mutate().request(modifiedRequest).build());
            
        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }
    
    private boolean isPublicPath(String path) {
        return path.startsWith("/api/auth/") || 
               path.startsWith("/actuator/") ||
               (path.startsWith("/api/restaurants") && path.contains("GET")) ||
               (path.startsWith("/api/menu") && path.contains("GET"));
    }
    
    @Override
    public int getOrder() {
        return -100; // High priority
    }
}
```

### 2.4 Update API Gateway Configuration

**File:** `api-gateway/src/main/resources/application.yml`

Add JWT secret:
```yaml
jwt:
  secret: your-256-bit-secret-key-here-must-be-at-least-32-characters-long
```

### 2.5 Update User Service to Use Same Secret

**File:** `user-service/src/main/resources/application.properties`

```properties
jwt.secret=your-256-bit-secret-key-here-must-be-at-least-32-characters-long
```

### 2.6 Remove Security from Backend Services

Since API Gateway now handles authentication, backend services can trust the gateway:

**File:** `restaurant-service/src/main/java/com/fooddelivery/restaurant/config/SecurityConfig.java`

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth
            .anyRequest().permitAll()  // Trust API Gateway
        )
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );
    
    return http.build();
}
```

Update service to read user info from headers:
```java
private Long getCurrentUserId(HttpServletRequest request) {
    String userId = request.getHeader("X-User-Id");
    return userId != null ? Long.parseLong(userId) : 1L; // Default for testing
}
```

### 2.7 Rebuild and Test

```powershell
# Rebuild API Gateway
docker-compose build api-gateway
docker-compose up -d api-gateway

# Test with JWT
$token = (Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -ContentType "application/json" -Body '{"email":"test@example.com","password":"password123"}').token

$headers = @{"Authorization"="Bearer $token"; "Content-Type"="application/json"}

# Should work
Invoke-RestMethod -Uri "http://localhost:8080/api/restaurants" -Method Post -Headers $headers -Body '{"name":"Test","description":"Test","address":"123 St","phone":"1234567890"}'

# Should fail (no token)
Invoke-RestMethod -Uri "http://localhost:8080/api/restaurants" -Method Post -ContentType "application/json" -Body '{"name":"Test","description":"Test","address":"123 St","phone":"1234567890"}'
```

---

## Step 3: Write Integration Tests (Phase 3)

### 3.1 Create Test Module

```powershell
mkdir integration-tests
cd integration-tests
```

### 3.2 Create Maven Project

**File:** `integration-tests/pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.fooddel</groupId>
    <artifactId>integration-tests</artifactId>
    <version>1.0.0</version>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.3</version>
    </parent>
    
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webflux</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>rest-assured</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

### 3.3 Create Test Class

**File:** `integration-tests/src/test/java/com/fooddel/integration/CompleteOrderFlowTest.java`

```java
package com.fooddel.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CompleteOrderFlowTest {
    
    private static String token;
    private static Long userId;
    private static Long restaurantId;
    private static Long menuItemId;
    private static Long orderId;
    
    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }
    
    @Test
    @Order(1)
    public void testUserRegistration() {
        userId = given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"Test User\",\"email\":\"test" + System.currentTimeMillis() + "@example.com\",\"password\":\"password123\"}")
        .when()
            .post("/api/auth/register")
        .then()
            .statusCode(200)
            .body("name", equalTo("Test User"))
            .extract().path("id");
    }
    
    @Test
    @Order(2)
    public void testUserLogin() {
        // Implementation
    }
    
    @Test
    @Order(3)
    public void testCreateRestaurant() {
        // Implementation
    }
    
    // Add more tests...
}
```

### 3.4 Run Tests

```powershell
cd integration-tests
mvn test
```

---

## Summary Checklist

### Phase 1: Testing ⏳
- [ ] Restart Docker Desktop
- [ ] Run `docker-compose up -d`
- [ ] Run `./test-complete-flow.ps1`
- [ ] Verify all steps pass

### Phase 2: API Gateway Security ⏳
- [ ] Add Spring Security dependencies to API Gateway
- [ ] Create JwtUtil class
- [ ] Create JwtAuthenticationFilter
- [ ] Configure shared JWT secret
- [ ] Update backend services to trust gateway
- [ ] Test authentication flow

### Phase 3: Integration Tests ⏳
- [ ] Create integration-tests module
- [ ] Write test cases for complete flow
- [ ] Run tests and verify
- [ ] Add to CI/CD pipeline

---

## Time Estimates

- **Phase 1 Completion:** 10 minutes (after Docker restart)
- **Phase 2 Implementation:** 2-3 hours
- **Phase 3 Implementation:** 4-6 hours

**Total Remaining:** ~7-9 hours

---

## Need Help?

Refer to these documents:
- `PHASE1_TESTING_SUMMARY.md` - Testing details
- `FINAL_STATUS_AND_NEXT_STEPS.md` - Overall project status
- `test-complete-flow.ps1` - Automated test script
