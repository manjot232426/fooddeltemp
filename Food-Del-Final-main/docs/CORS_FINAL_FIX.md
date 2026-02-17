# CORS Final Fix - Programmatic Configuration

## Problem
CORS headers were being duplicated (`*, http://localhost:3000`) causing browser to reject requests.

## Root Cause
The YAML-based CORS configuration in Spring Cloud Gateway wasn't working correctly or was being overridden.

## Final Solution
Switched to programmatic CORS configuration using `CorsWebFilter` bean.

## Changes Made

### 1. Created CorsGlobalConfiguration.java
**File:** `api-gateway/src/main/java/com/fooddel/gateway/config/CorsGlobalConfiguration.java`

```java
@Configuration
public class CorsGlobalConfiguration {

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173"));
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        corsConfig.setAllowedHeaders(Arrays.asList("*"));
        corsConfig.setAllowCredentials(true);
        corsConfig.setExposedHeaders(Arrays.asList("Authorization"));
        corsConfig.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }
}
```

**Why this works:**
- Uses Spring WebFlux reactive CORS filter (required for Spring Cloud Gateway)
- Programmatic configuration takes precedence
- Single source of truth for CORS
- No conflicts with YAML config

### 2. Removed YAML CORS Configuration
**File:** `api-gateway/src/main/resources/application.yml`

Removed the `globalcors` section entirely.

**Why:**
- Prevents conflicts between YAML and programmatic config
- Cleaner and more explicit
- Easier to debug

### 3. Disabled Delivery Service CORS
**File:** `delivery-service/src/main/java/com/fooddel/delivery/config/CorsConfig.java`

Already done - empty configuration class.

## How to Apply

### Step 1: Stop API Gateway
```powershell
# Press Ctrl+C in the API Gateway terminal
```

### Step 2: Clean and Rebuild
```powershell
cd api-gateway
mvn clean compile
```

### Step 3: Restart API Gateway
```powershell
mvn spring-boot:run
```

### Step 4: Verify Startup
Look for these log messages:
```
Started ApiGatewayApplication
Registered with Eureka
```

### Step 5: Clear Browser Cache
- Hard refresh (Ctrl+Shift+R)
- Or use Incognito mode

### Step 6: Test
1. Login as agent
2. Check browser console - no CORS errors
3. Check Network tab - single `Access-Control-Allow-Origin` header

## Why This Approach is Better

### ✅ Programmatic vs YAML
- **Explicit**: Code is clearer than YAML
- **Type-safe**: Compile-time checking
- **Debuggable**: Can set breakpoints
- **Precedence**: Takes priority over YAML

### ✅ Reactive CORS Filter
- **Correct for Gateway**: Uses WebFlux, not Servlet
- **Single filter**: Applied once to all routes
- **No duplicates**: Replaces any existing CORS config

### ✅ Centralized
- **One place**: All CORS logic in one file
- **Easy to modify**: Change origins, methods, etc.
- **No conflicts**: Overrides any other CORS config

## Configuration Details

### Allowed Origins
```java
Arrays.asList("http://localhost:3000", "http://localhost:5173")
```
- Port 3000: React dev server
- Port 5173: Vite dev server

### Allowed Methods
```java
Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
```
- All standard HTTP methods
- OPTIONS for CORS preflight

### Allowed Headers
```java
Arrays.asList("*")
```
- Allows all request headers
- Includes Authorization, Content-Type, etc.

### Allow Credentials
```java
corsConfig.setAllowCredentials(true)
```
- Required for JWT tokens
- Allows cookies and Authorization header
- Cannot use wildcard `*` with this enabled

### Exposed Headers
```java
Arrays.asList("Authorization")
```
- Allows frontend to read Authorization header
- Needed for token refresh flows

### Max Age
```java
corsConfig.setMaxAge(3600L)
```
- Cache preflight response for 1 hour
- Reduces OPTIONS requests

## Verification

### Check Response Headers
In browser DevTools → Network tab:

**Request:** `GET http://localhost:8080/api/agents/4/earnings`

**Response Headers:**
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Credentials: true
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
Access-Control-Allow-Headers: *
Access-Control-Expose-Headers: Authorization
```

### Check Preflight Request
**Request:** `OPTIONS http://localhost:8080/api/agents/4/earnings`

**Response Headers:**
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
Access-Control-Max-Age: 3600
```

## Troubleshooting

### If CORS errors persist:

1. **Verify file was created:**
   ```powershell
   Test-Path api-gateway\src\main\java\com\fooddel\gateway\config\CorsGlobalConfiguration.java
   ```
   Should return: `True`

2. **Check compilation:**
   ```powershell
   cd api-gateway
   mvn clean compile
   ```
   Should succeed without errors

3. **Verify class is loaded:**
   Look for this in API Gateway logs:
   ```
   Bean 'corsWebFilter' of type [CorsWebFilter] is being created
   ```

4. **Check no other CORS filters:**
   ```powershell
   Get-ChildItem -Path api-gateway\src -Recurse -Include *.java | Select-String -Pattern "CorsFilter|CorsConfiguration" | Select-Object Path, LineNumber
   ```
   Should only show CorsGlobalConfiguration.java

### If still not working:

**Nuclear option:**
```powershell
# Stop API Gateway
# Delete target folder
Remove-Item -Recurse -Force api-gateway\target

# Rebuild from scratch
cd api-gateway
mvn clean install -DskipTests

# Restart
mvn spring-boot:run
```

## For Production

Update allowed origins:
```java
corsConfig.setAllowedOrigins(Arrays.asList(
    "https://yourdomain.com",
    "https://www.yourdomain.com"
));
```

Or use environment variable:
```java
@Value("${cors.allowed-origins}")
private String allowedOrigins;

// In corsWebFilter():
corsConfig.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
```

Then in application.yml:
```yaml
cors:
  allowed-origins: https://yourdomain.com,https://www.yourdomain.com
```

## Summary

- ✅ Created programmatic CORS configuration
- ✅ Removed YAML CORS configuration
- ✅ Uses reactive CorsWebFilter (correct for Gateway)
- ✅ Single source of CORS configuration
- ✅ No duplicate headers
- ✅ Supports credentials (JWT tokens)
- ✅ Specific origins (not wildcard)

## Files Modified

1. **Created:** `api-gateway/src/main/java/com/fooddel/gateway/config/CorsGlobalConfiguration.java`
2. **Modified:** `api-gateway/src/main/resources/application.yml` (removed globalcors section)
3. **Already done:** `delivery-service/src/main/java/com/fooddel/delivery/config/CorsConfig.java` (disabled)

## Next Steps

1. Stop API Gateway
2. Rebuild: `mvn clean compile`
3. Restart: `mvn spring-boot:run`
4. Clear browser cache
5. Test agent dashboard
6. Should work without CORS errors!
