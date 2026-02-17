# Docker Startup Verification Guide

## Command Executed
```powershell
docker-compose up -d --no-cache delivery-service api-gateway
```

This will:
1. Rebuild images without cache (includes latest code changes)
2. Start delivery-service and api-gateway containers
3. Run in detached mode (-d)

## Wait Time
Services need 30-60 seconds to:
- Build Docker images
- Start containers
- Connect to Eureka
- Register with service registry
- Become healthy

## Verification Steps

### Step 1: Check Container Status
```powershell
docker-compose ps
```

**Expected output:**
```
NAME                STATUS              PORTS
api-gateway         Up X seconds        0.0.0.0:8080->8080/tcp
delivery-service    Up X seconds        0.0.0.0:8085->8085/tcp
```

Both should show "Up" status.

### Step 2: Check Logs

**API Gateway logs:**
```powershell
docker-compose logs -f api-gateway
```

**Look for:**
```
Started ApiGatewayApplication
Registered with Eureka
Bean 'corsWebFilter' of type [CorsWebFilter] is being created
```

Press Ctrl+C to exit logs.

**Delivery Service logs:**
```powershell
docker-compose logs -f delivery-service
```

**Look for:**
```
Started DeliveryServiceApplication
Registered with Eureka
Mapped "{[/agents/**]}"
```

Press Ctrl+C to exit logs.

### Step 3: Check Eureka Dashboard
Open: http://localhost:8761

**Should see:**
- API-GATEWAY (status: UP)
- DELIVERY-SERVICE (status: UP)
- USER-SERVICE (status: UP)
- Other services...

**If services show as DOWN:**
- Wait another 30 seconds
- Refresh the page
- Check logs for errors

### Step 4: Test API Gateway CORS

**PowerShell:**
```powershell
curl.exe -X OPTIONS http://localhost:8080/api/agents/4/earnings `
  -H "Origin: http://localhost:3000" `
  -H "Access-Control-Request-Method: GET" `
  -i
```

**Expected response headers:**
```
HTTP/1.1 200 OK
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
Access-Control-Allow-Credentials: true
Access-Control-Allow-Headers: *
```

**Should NOT see:**
```
Access-Control-Allow-Origin: *, http://localhost:3000  ❌
```

### Step 5: Test Delivery Service Endpoint

**Get agent earnings (replace with valid agent ID):**
```powershell
# First, login to get token
$loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"email":"agent@fooddel.com","password":"password"}'

$token = $loginResponse.token

# Then test earnings endpoint
Invoke-RestMethod -Uri "http://localhost:8080/api/agents/4/earnings" `
  -Method GET `
  -Headers @{
    "Authorization" = "Bearer $token"
    "Origin" = "http://localhost:3000"
  }
```

**Expected response:**
```json
{
  "agentId": 4,
  "todayEarnings": 0.0,
  "todayDeliveries": 0,
  "weekEarnings": 0.0,
  "weekDeliveries": 0,
  "monthEarnings": 0.0,
  "monthDeliveries": 0,
  "averageEarningsPerDelivery": 0.0
}
```

### Step 6: Test Frontend

1. **Clear browser cache:**
   - Hard refresh (Ctrl+Shift+R)
   - Or use Incognito mode

2. **Open application:**
   - Go to http://localhost:3000/login

3. **Login as agent:**
   - Email: `agent@fooddel.com`
   - Password: `password`

4. **Check browser console (F12):**
   - Should see NO CORS errors
   - Should see successful API calls

5. **Check Network tab:**
   - Find request to `/api/agents/4/earnings`
   - Check Response Headers
   - Should see: `Access-Control-Allow-Origin: http://localhost:3000`
   - Should NOT see duplicate origins

6. **Verify dashboard loads:**
   - Should show earnings (0 if no deliveries)
   - Should show stats
   - No error messages

## Troubleshooting

### Issue: Containers won't start

**Check logs:**
```powershell
docker-compose logs api-gateway
docker-compose logs delivery-service
```

**Common errors:**
- Port already in use → Stop other services
- Build failed → Check Dockerfile
- Connection refused → Check dependencies

### Issue: Services not registering with Eureka

**Check Eureka is running:**
```powershell
docker-compose ps eureka-server
```

**Check network connectivity:**
```powershell
docker-compose exec api-gateway ping eureka-server
```

**Restart services:**
```powershell
docker-compose restart api-gateway delivery-service
```

### Issue: CORS errors still appear

**Verify new code is deployed:**
```powershell
# Check if CorsGlobalConfiguration exists in container
docker-compose exec api-gateway ls -la /app/com/fooddel/gateway/config/
```

**Rebuild without cache:**
```powershell
docker-compose build --no-cache api-gateway
docker-compose up -d api-gateway
```

**Check logs for CORS filter:**
```powershell
docker-compose logs api-gateway | Select-String -Pattern "cors"
```

### Issue: 503 Service Unavailable

**Check service health:**
```powershell
docker-compose ps
```

**Check if registered with Eureka:**
- Open http://localhost:8761
- Look for DELIVERY-SERVICE

**Check database connection:**
```powershell
docker-compose logs delivery-service | Select-String -Pattern "mysql|database"
```

**Restart delivery service:**
```powershell
docker-compose restart delivery-service
```

### Issue: Database connection errors

**Check MySQL is running:**
```powershell
docker-compose ps mysqldb
```

**Check MySQL logs:**
```powershell
docker-compose logs mysqldb
```

**Restart MySQL:**
```powershell
docker-compose restart mysqldb
```

**Wait for health check:**
```powershell
# Wait 30 seconds, then restart services
Start-Sleep -Seconds 30
docker-compose restart delivery-service
```

## Quick Commands Reference

**View all logs:**
```powershell
docker-compose logs -f
```

**View specific service logs:**
```powershell
docker-compose logs -f api-gateway
docker-compose logs -f delivery-service
```

**Restart services:**
```powershell
docker-compose restart api-gateway delivery-service
```

**Stop services:**
```powershell
docker-compose stop api-gateway delivery-service
```

**Remove and rebuild:**
```powershell
docker-compose down api-gateway delivery-service
docker-compose up -d --build api-gateway delivery-service
```

**Check container status:**
```powershell
docker-compose ps
```

**Execute command in container:**
```powershell
docker-compose exec api-gateway sh
```

## Success Indicators

✅ Containers show "Up" status
✅ No errors in logs
✅ Services registered in Eureka
✅ CORS headers correct (single origin)
✅ API endpoints respond
✅ Frontend loads without errors
✅ Agent dashboard displays data

## Timeline

- **0-30 seconds:** Building images
- **30-60 seconds:** Starting containers
- **60-90 seconds:** Registering with Eureka
- **90+ seconds:** Ready to serve requests

## Next Steps After Verification

1. ✅ Verify containers are up
2. ✅ Check Eureka registration
3. ✅ Test CORS headers
4. ✅ Clear browser cache
5. ✅ Test frontend login
6. ✅ Verify agent dashboard loads
7. ✅ Check for CORS errors (should be none)

## If Everything Works

You should now be able to:
- Login as agent
- View dashboard with earnings
- See active deliveries
- Navigate all agent pages
- No CORS errors in console
- All API calls succeed

## If Issues Persist

1. Check all verification steps above
2. Review logs for specific errors
3. Verify code changes are in containers
4. Try complete rebuild:
   ```powershell
   docker-compose down
   docker-compose build --no-cache
   docker-compose up -d
   ```

## Monitoring

Keep logs open while testing:
```powershell
# Terminal 1
docker-compose logs -f api-gateway

# Terminal 2
docker-compose logs -f delivery-service
```

Watch for:
- Incoming requests
- CORS headers being added
- Any errors or exceptions
- Response status codes
