# Feature 2: Restaurant Owner Management - Implementation Guide

## Overview
Implementing ownership verification and owner-specific views to ensure only restaurant owners can manage their own restaurants and menus.

## Current Issues
1. ❌ Anyone can create restaurants
2. ❌ No ownership verification on restaurant updates
3. ❌ No ownership verification on menu item management
4. ❌ No owner-specific filtering (already exists but needs enhancement)

## Components to Create/Modify

### 1. Restaurant Service - Add User Context
**File:** `restaurant-service/src/main/java/com/fooddelivery/restaurant/security/UserContext.java` (NEW)

**Purpose:**
- Extract user information from JWT token passed by API Gateway
- Store user ID and role in thread-local context
- Provide helper methods to get current user

### 2. Restaurant Service - Add Request Filter
**File:** `restaurant-service/src/main/java/com/fooddelivery/restaurant/security/UserContextFilter.java` (NEW)

**Purpose:**
- Intercept incoming requests
- Extract `X-User-Email` and `X-User-Role` headers from API Gateway
- Populate UserContext for the request

### 3. Update RestaurantService
**File:** `restaurant-service/src/main/java/com/fooddelivery/restaurant/service/RestaurantService.java` (MODIFY)

**Changes:**
- Add ownership verification on create (set ownerId from current user)
- Add ownership verification on update (only owner can update)
- Add ownership verification on delete (only owner can delete)
- Add ownership verification on status change (only owner can change)

### 4. Update MenuItemService
**File:** `restaurant-service/src/main/java/com/fooddelivery/restaurant/service/MenuItemService.java` (MODIFY)

**Changes:**
- Re-enable authorization checks (currently commented out)
- Verify restaurant ownership before menu operations
- Use UserContext instead of SecurityContext

### 5. Update API Gateway JWT Filter
**File:** `api-gateway/src/main/java/com/fooddel/gateway/filter/JwtAuthenticationFilter.java` (MODIFY)

**Changes:**
- Extract user ID from database lookup
- Add `X-User-Id` header to downstream requests
- Add `X-User-Role` header to downstream requests

### 6. Create Owner Dashboard Endpoints
**File:** `restaurant-service/src/main/java/com/fooddelivery/restaurant/controller/OwnerDashboardController.java` (NEW)

**Endpoints:**
- `GET /api/owner/restaurants` - Get my restaurants
- `GET /api/owner/restaurants/{id}/stats` - Get restaurant statistics
- `GET /api/owner/restaurants/{id}/orders` - Get restaurant orders
- `GET /api/owner/dashboard` - Get owner dashboard summary

## Implementation Steps

### Step 1: Create UserContext and Filter in Restaurant Service
### Step 2: Update RestaurantService with ownership verification
### Step 3: Update MenuItemService with ownership verification
### Step 4: Update API Gateway to pass user information
### Step 5: Create OwnerDashboardController
### Step 6: Test ownership verification
### Step 7: Test owner dashboard

## Security Rules

1. **Restaurant Creation:**
   - Only users with OWNER role can create restaurants
   - ownerId automatically set to current user
   - Cannot create restaurant for another user

2. **Restaurant Update:**
   - Only the restaurant owner can update
   - Admin can update any restaurant
   - Cannot change ownerId

3. **Restaurant Delete:**
   - Only the restaurant owner can delete
   - Admin can delete any restaurant

4. **Menu Item Management:**
   - Only the restaurant owner can add/update/delete menu items
   - Admin can manage any menu items
   - Verify restaurant ownership before any menu operation

5. **Owner Dashboard:**
   - Owners can only see their own restaurants
   - Owners can see orders for their restaurants
   - Owners can see statistics for their restaurants

## API Examples

```bash
# Create restaurant (owner only)
POST /api/restaurants
Authorization: Bearer <owner-jwt-token>
{
  "name": "Pizza Palace",
  "address": "123 Main St",
  "phone": "1234567890",
  "description": "Best pizza in town"
}
# ownerId automatically set from JWT

# Update restaurant (owner only)
PUT /api/restaurants/5
Authorization: Bearer <owner-jwt-token>
{
  "name": "Pizza Palace Updated",
  "address": "123 Main St",
  "phone": "1234567890"
}
# Fails if not owner or admin

# Get my restaurants (owner only)
GET /api/owner/restaurants
Authorization: Bearer <owner-jwt-token>

# Get restaurant statistics (owner only)
GET /api/owner/restaurants/5/stats
Authorization: Bearer <owner-jwt-token>
```

## Testing Checklist

- [ ] Owner can create restaurant (ownerId auto-set)
- [ ] Non-owner cannot create restaurant
- [ ] Owner can update their restaurant
- [ ] Owner cannot update other's restaurant
- [ ] Admin can update any restaurant
- [ ] Owner can delete their restaurant
- [ ] Owner cannot delete other's restaurant
- [ ] Owner can add menu items to their restaurant
- [ ] Owner cannot add menu items to other's restaurant
- [ ] Owner can see only their restaurants
- [ ] Owner can see orders for their restaurants
- [ ] Owner dashboard shows correct statistics

## Next Steps After Implementation

1. Add restaurant analytics
2. Add revenue tracking
3. Add order management for owners
4. Add menu item popularity tracking
5. Add customer reviews management
