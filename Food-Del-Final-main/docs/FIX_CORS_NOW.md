# Fix CORS Error - Step by Step

## Current Error
```
Access-Control-Allow-Origin header contains multiple values '*, http://localhost:3000'
```

## Why This Is Still Happening

The wildcard `*` is still appearing, which means:
1. Services haven't been restarted after the code changes, OR
2. Browser is caching old responses, OR
3. There's another service in the chain adding CORS headers

## Complete Fix - Follow These Steps Exactly

### Step 1: Stop ALL Running Services

**Stop everything:**
```powershell
# Press Ctrl+C in each terminal running a service
# Or kill all Java processes:
Get-Process | Where-Object {$_.ProcessName -eq "java"} | Stop-Process -Force
```

### Step 2: Verify Files Are Correct

**Check API Gateway CORS config:**
```powershell
# Open this file and verify:
notepad api-gateway\src\main\resources\application.yml
```

Should have:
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

**Check Delivery Service CORS is disabled:**
```powershell
notepad delivery-service\src\main\java\com\fooddel\delivery\config\CorsConfig.java
```

Should be:
```java
package com.fooddel.delivery.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class CorsConfig {
    // CORS is now handled by API Gateway
    // No need for service-level CORS configuration
}
```

### Step 3: Clean and Rebuild

```powershell
# Clean API Gateway
cd api-gateway
mvn clean
cd ..

# Clean Delivery Service
cd delivery-service
mvn clean
cd ..
```

### Step 4: Start Services in Order

**Terminal 1 - Eureka (if not running):**
```powershell
cd eureka-server
mvn spring-boot:run
```
Wait for: "Started EurekaServerApplication"

**Terminal 2 - API Gateway:**
```powershell
cd api-gateway
mvn spring-boot:run
```
Wait for: "Started ApiGatewayApplication"

**Terminal 3 - User Service:**
```powershell
cd user-service
mvn spring-boot:run
```
Wait for: "Started UserServiceApplication"

**Terminal 4 - Delivery Service:**
```powershell
cd delivery-service
mvn spring-boot:run
```
Wait for: "Started DeliveryServiceApplication"

### Step 5: Verify Eureka Registration

Open: http://localhost:8761

You should see:
- API-GATEWAY
- USER-SERVICE
- DELIVERY-SERVICE

All should be "UP"

### Step 6: Clear Browser Cache Completely

**Option A - Hard Refresh:**
1. Open DevTools (F12)
2. Right-click the refresh button
3. Select "Empty Cache and Hard Reload"

**Option B - Clear All:**
1. Press Ctrl+Shift+Delete
2. Select "Cached images and files"
3. Click "Clear data"

**Option C - Incognito:**
1. Open new Incognito/Private window
2. Go to http://localhost:3000

### Step 7: Test

1. Go to http://localhost:3000/login
2. Login as agent: `agent@fooddel.com` / `password`
3. Should redirect to agent dashboard
4. Open DevTools (F12) → Network tab
5. Look for the request to `/api/agents/4/earnings`
6. Check Response Headers

**Should see:**
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Credentials: true
```

**Should NOT see:**
```
Access-Control-Allow-Origin: *, http://localhost:3000  ❌
```

## If Still Not Working

### Check 1: Verify API Gateway is Using New Config

In API Gateway terminal, look for logs showing CORS configuration. You should see something like:
```
Mapped CORS configuration for [/**]
```

### Check 2: Test API Gateway Directly

```powershell
# Test OPTIONS request (CORS preflight)
curl -X OPTIONS http://localhost:8080/api/agents/4/earnings `
  -H "Origin: http://localhost:3000" `
  -H "Access-Control-Request-Method: GET" `
  -v
```

Look for response headers:
```
< Access-Control-Allow-Origin: http://localhost:3000
< Access-Control-Allow-Credentials: true
```

### Check 3: Verify No Other CORS Sources

```powershell
# Search for any CORS configuration in all services
Get-ChildItem -Path . -Recurse -Include *.java,*.yml | Select-String -Pattern "allowed-origins|AllowedOrigins|setAllowedOrigins" | Select-Object Path, LineNumber, Line
```

Should only find:
- `api-gateway/src/main/resources/application.yml` (our config)
- `delivery-service/.../WebSocketConfig.java` (WebSocket only, not REST)

### Check 4: Port Conflicts

Make sure no other services are running on these ports:
```powershell
netstat -ano | findstr ":8080"  # API Gateway
netstat -ano | findstr ":8085"  # Delivery Service
netstat -ano | findstr ":8761"  # Eureka
```

## Alternative: Temporary Workaround

If you need to test immediately while debugging CORS, you can temporarily disable CORS in the browser:

**Chrome:**
```powershell
# Close all Chrome windows first
chrome.exe --disable-web-security --user-data-dir="C:/temp/chrome-dev"
```

**Note:** This is ONLY for testing! Never use in production.

## Nuclear Option: Complete Reset

If nothing works:

```powershell
# 1. Stop all services
Get-Process | Where-Object {$_.ProcessName -eq "java"} | Stop-Process -Force

# 2. Delete all target folders
Get-ChildItem -Path . -Recurse -Directory -Filter "target" | Remove-Item -Recurse -Force

# 3. Rebuild everything
mvn clean install -DskipTests

# 4. Start services one by one (see Step 4 above)
```

## Expected Result

After following all steps:
- ✅ No CORS errors in browser console
- ✅ Agent dashboard loads successfully
- ✅ Network tab shows status 200
- ✅ Response headers show single origin
- ✅ Data displays correctly

## Still Having Issues?

Check these common mistakes:

1. **Services not restarted** - Must restart after code changes
2. **Browser cache** - Must clear or use incognito
3. **Wrong port** - Frontend must be on 3000 or 5173
4. **Old process running** - Kill all Java processes first
5. **Wrong config file** - Make sure editing the right application.yml
6. **Typo in YAML** - YAML is whitespace-sensitive
7. **Not waiting for startup** - Services need 30-60 seconds to register

## Debug Checklist

- [ ] Stopped all services
- [ ] Verified API Gateway config file
- [ ] Verified Delivery Service CorsConfig.java
- [ ] Cleaned both projects (mvn clean)
- [ ] Started Eureka first
- [ ] Started API Gateway second
- [ ] Started User Service third
- [ ] Started Delivery Service fourth
- [ ] Checked Eureka dashboard - all services UP
- [ ] Cleared browser cache
- [ ] Tested in incognito window
- [ ] Checked Network tab response headers
- [ ] No CORS errors in console

If all checked and still failing, there may be another service or proxy in the chain adding CORS headers.
