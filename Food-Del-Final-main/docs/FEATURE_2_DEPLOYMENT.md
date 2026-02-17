# Feature 2: Restaurant Owner Management - Deployment Guide

## ✅ Implementation Complete

All code changes for Feature 2 have been completed. The feature is ready for deployment and testing.

## Changes Summary

### 1. Repository Methods Added
- `MenuItemRepository.countByRestaurantId(Long restaurantId)`
- `MenuItemRepository.countByRestaurantIdAndAvailable(Long restaurantId, Boolean available)`

### 2. API Gateway Routes Updated
- Added `/api/owner/**` route to restaurant-service
- Owner dashboard endpoints now accessible through gateway

### 3. Test Script Created
- `test-owner-features.ps1` - Comprehensive test suite for ownership verification

## Deployment Steps

### Step 1: Ensure Docker Desktop is Running
```powershell
# Check if Docker is running
docker ps
```

If Docker Desktop is not running, start it from the Windows Start menu.

### Step 2: Rebuild Affected Services
```powershell
# Rebuild restaurant-service and api-gateway
docker-compose build restaurant-service api-gateway

# This will take a few minutes
```

### Step 3: Restart Services
```powershell
# Stop all services
docker-compose down

# Start all services
docker-compose up -d

# Wait for services to be healthy (about 30-60 seconds)
```

### Step 4: Verify Services are Running
```powershell
# Check service status
docker-compose ps

# All services should show "Up" or "healthy"
```

### Step 5: Run Feature 2 Tests
```powershell
# Run the comprehensive test suite
.\test-owner-features.ps1
```

## Expected Test Results

The test script will verify:

1. ✅ Owner 1 and Owner 2 can register and login
2. ✅ Each owner can create their own restaurant
3. ✅ ownerId is automatically set from JWT token
4. ✅ Owners can update their own restaurants
5. ✅ Owners CANNOT update other owners' restaurants (403 Forbidden)
6. ✅ Owners can add menu items to their restaurants
7. ✅ Owner dashboard shows correct statistics
8. ✅ Owner can view their restaurant list
9. ✅ Owner can view their restaurant statistics
10. ✅ Owner CANNOT view other owners' statistics (403 Forbidden)
11. ✅ Admin can update any restaurant (override)

## API Endpoints Added

### Owner Dashboard Endpoints

1. **Get My Restaurants**
   ```
   GET /api/owner/restaurants
   Authorization: Bearer <owner-token>
   ```
   Returns list of restaurants owned by current user.

2. **Get Restaurant Statistics**
   ```
   GET /api/owner/restaurants/{id}/stats
   Authorization: Bearer <owner-token>
   ```
   Returns detailed statistics for a specific restaurant (only if owned by user or user is admin).

3. **Get Owner Dashboard**
   ```
   GET /api/owner/dashboard
   Authorization: Bearer <owner-token>
   ```
   Returns complete dashboard with:
   - Total/active/inactive restaurants
   - Total/available menu items
   - Total orders
   - Restaurant list with basic info

## Security Features Implemented

### Ownership Verification
- Restaurant creation automatically sets ownerId from JWT
- Only owner or admin can update/delete restaurants
- Only owner or admin can change restaurant status
- Only owner or admin can manage menu items

### User Context System
- API Gateway extracts user info from JWT
- Passes user info via headers to downstream services:
  - `X-User-Id`: User ID
  - `X-User-Email`: User email
  - `X-User-Role`: User role (CUSTOMER, OWNER, ADMIN, AGENT)
- Restaurant service uses UserContext for authorization

### Role-Based Access
- **OWNER**: Can manage only their own restaurants
- **ADMIN**: Can manage all restaurants (override)
- **CUSTOMER**: Cannot create/update restaurants
- **AGENT**: Cannot create/update restaurants

## Troubleshooting

### Issue: Docker Desktop Not Running
**Solution:** Start Docker Desktop from Windows Start menu and wait for it to fully start.

### Issue: Services Not Starting
**Solution:**
```powershell
# Clean up and restart
docker-compose down -v
docker-compose up -d
```

### Issue: 403 Forbidden on Restaurant Creation
**Cause:** User role is not OWNER
**Solution:** Register with role "OWNER" or use admin to update user role.

### Issue: Cannot Update Restaurant
**Cause:** Trying to update restaurant owned by another user
**Solution:** This is expected behavior. Only owner or admin can update.

### Issue: Dashboard Shows 0 Orders
**Cause:** Order service might not be responding or no orders exist
**Solution:** This is normal if no orders have been placed yet.

## Files Modified

### Created (5 files):
1. `restaurant-service/src/main/java/com/fooddelivery/restaurant/security/UserContext.java`
2. `restaurant-service/src/main/java/com/fooddelivery/restaurant/security/UserContextFilter.java`
3. `restaurant-service/src/main/java/com/fooddelivery/restaurant/controller/OwnerDashboardController.java`
4. `restaurant-service/src/main/java/com/fooddelivery/restaurant/service/OwnerDashboardService.java`
5. `test-owner-features.ps1`

### Modified (7 files):
1. `api-gateway/src/main/java/com/fooddel/gateway/util/JwtUtil.java`
2. `api-gateway/src/main/java/com/fooddel/gateway/filter/JwtAuthenticationFilter.java`
3. `api-gateway/src/main/resources/application.yml`
4. `user-service/src/main/java/com/fooddelivery/user_service/security/JwtUtil.java`
5. `user-service/src/main/java/com/fooddelivery/user_service/service/AuthServiceImpl.java`
6. `restaurant-service/src/main/java/com/fooddelivery/restaurant/service/RestaurantService.java`
7. `restaurant-service/src/main/java/com/fooddelivery/restaurant/repository/MenuItemRepository.java`

## Next Steps

After successful deployment and testing of Feature 2:

1. ✅ Feature 1: Administrator Role & Functions - COMPLETE
2. ✅ Feature 2: Restaurant Owner Management - COMPLETE
3. ⏳ Feature 3: Order Tracking for Customers - PENDING
4. ⏳ Feature 4: Promotional Messages - PENDING

Ready to proceed with Feature 3 implementation.
