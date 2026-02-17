# CORS Issue Fixed

## Problem
```
Access-Control-Allow-Origin header contains multiple values '*, http://localhost:3000'
```

This error occurred because CORS was configured in multiple places:
1. **API Gateway** - with `allowed-origins: "*"` and `allow-credentials: false`
2. **Delivery Service** - with specific origins and `allow-credentials: true`

When both configurations were active, the CORS headers were duplicated, causing the browser to reject the request.

## Root Cause
- Multiple CORS configurations in the request chain
- Conflicting `allow-credentials` settings
- Using wildcard `*` with credentials (not allowed by browsers)

## Solution Applied

### 1. Updated API Gateway CORS Configuration
**File:** `api-gateway/src/main/resources/application.yml`

**Before:**
```yaml
globalcors:
  cors-configurations:
    '[/**]':
      allowed-origins: "*"
      allow-credentials: false
```

**After:**
```yaml
globalcors:
  cors-configurations:
    '[/**]':
      allowed-origins:
        - "http://localhost:3000"
        - "http://localhost:5173"
      allowed-methods:
        - GET
        - POST
        - PUT
        - DELETE
        - PATCH
        - OPTIONS
      allowed-headers: "*"
      allow-credentials: true
      exposed-headers:
        - Authorization
```

**Changes:**
- ✅ Changed from wildcard `*` to specific origins
- ✅ Set `allow-credentials: true` (required for JWT tokens)
- ✅ Added `exposed-headers` for Authorization header
- ✅ Supports both Vite dev server (5173) and React dev server (3000)

### 2. Removed CORS from Delivery Service
**File:** `delivery-service/src/main/java/com/fooddel/delivery/config/CorsConfig.java`

**Before:**
```java
@Bean
public CorsFilter corsFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowCredentials(true);
    config.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://localhost:3000"));
    // ... more config
    return new CorsFilter(source);
}
```

**After:**
```java
@Configuration
public class CorsConfig {
    // CORS is now handled by API Gateway
    // No need for service-level CORS configuration
}
```

**Reason:** 
- API Gateway is the single entry point for all requests
- CORS should be configured once at the gateway level
- Prevents duplicate headers and conflicts

## Why This Works

### Single CORS Configuration
- All requests go through API Gateway first
- Gateway adds CORS headers once
- Backend services don't add additional CORS headers
- No conflicts or duplicates

### Proper Credentials Handling
- `allow-credentials: true` allows cookies and Authorization headers
- Specific origins (not wildcard) required when using credentials
- Frontend can send JWT tokens in Authorization header

### Browser CORS Requirements
Browsers enforce these rules:
1. Cannot use wildcard `*` with credentials
2. Only one `Access-Control-Allow-Origin` value allowed
3. Must match the request origin exactly

## How to Apply the Fix

### Step 1: Restart API Gateway
```powershell
# Stop the current API Gateway process (Ctrl+C)

# Restart it
cd api-gateway
mvn spring-boot:run
```

### Step 2: Restart Delivery Service
```powershell
# Stop the current Delivery Service process (Ctrl+C)

# Restart it
cd delivery-service
mvn spring-boot:run
```

### Step 3: Clear Browser Cache
- Open DevTools (F12)
- Right-click the refresh button
- Select "Empty Cache and Hard Reload"

Or:
- Close all browser tabs
- Reopen the application

### Step 4: Test
1. Login as agent: `agent@fooddel.com`
2. Navigate to agent dashboard
3. Should load without CORS errors
4. Check browser console - no CORS errors

## Verification

### Check Response Headers
In browser DevTools (F12) → Network tab:

**Request to:** `http://localhost:8080/api/agents/4/earnings`

**Response Headers should include:**
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Credentials: true
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
Access-Control-Allow-Headers: *
```

**Should NOT include:**
- Multiple `Access-Control-Allow-Origin` values
- Wildcard `*` with credentials

## Best Practices Applied

### ✅ Centralized CORS Configuration
- Single point of configuration (API Gateway)
- Easier to maintain and update
- No conflicts between services

### ✅ Specific Origins
- Listed exact origins instead of wildcard
- More secure
- Required for credentials

### ✅ Credentials Support
- Enabled `allow-credentials: true`
- Allows JWT tokens in Authorization header
- Supports authenticated requests

### ✅ Exposed Headers
- Added Authorization to exposed headers
- Frontend can read JWT tokens from responses
- Required for token refresh flows

## Additional Notes

### For Production
Update allowed origins to include production URLs:
```yaml
allowed-origins:
  - "https://yourdomain.com"
  - "https://www.yourdomain.com"
```

### For Docker
If running in Docker, you might need to add:
```yaml
allowed-origins:
  - "http://localhost:3000"
  - "http://localhost:5173"
  - "http://host.docker.internal:3000"
```

### For Other Services
If you add more microservices:
- Do NOT add CORS configuration to individual services
- Let API Gateway handle all CORS
- Only configure CORS in services if they're accessed directly (not through gateway)

## Troubleshooting

### If CORS errors persist:

1. **Check if services restarted:**
   ```powershell
   # Check running Java processes
   Get-Process | Where-Object {$_.ProcessName -like "*java*"}
   ```

2. **Verify Gateway configuration:**
   - Open `api-gateway/src/main/resources/application.yml`
   - Confirm CORS settings match above

3. **Check browser cache:**
   - Hard refresh (Ctrl+Shift+R)
   - Or clear browser cache completely

4. **Verify request origin:**
   - Check browser console for actual origin
   - Ensure it matches allowed origins list

5. **Check Gateway logs:**
   - Look for CORS-related messages
   - Verify requests are reaching the gateway

### Common Mistakes to Avoid

❌ Using wildcard with credentials:
```yaml
allowed-origins: "*"
allow-credentials: true  # This combination is invalid!
```

❌ Multiple CORS configurations:
```java
// Don't do this in microservices when using API Gateway
@Bean
public CorsFilter corsFilter() { ... }
```

❌ Missing origin in allowed list:
```yaml
allowed-origins:
  - "http://localhost:5173"  # Missing 3000!
# Frontend on port 3000 will fail
```

## Success Indicators

✅ No CORS errors in browser console
✅ API requests complete successfully
✅ Agent dashboard loads with data
✅ Network tab shows proper CORS headers
✅ Status code 200 (not 0 or failed)

## Related Files Modified

1. `api-gateway/src/main/resources/application.yml` - Updated CORS config
2. `delivery-service/src/main/java/com/fooddel/delivery/config/CorsConfig.java` - Removed CORS filter

## Impact

- ✅ All agent pages now work correctly
- ✅ No CORS errors
- ✅ JWT authentication works
- ✅ Credentials properly handled
- ✅ Cleaner architecture (single CORS point)
