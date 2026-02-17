# Feature 1: Administrator Role & Functions - Implementation Guide

## Overview
Implementing comprehensive admin management functionality including user management, role assignment, and system monitoring.

## Components to Create/Modify

### 1. Admin Controller (NEW)
**File:** `user-service/src/main/java/com/fooddelivery/user_service/controller/AdminController.java`

**Endpoints:**
- `GET /api/admin/users` - Get all users with pagination
- `GET /api/admin/users/{id}` - Get user by ID
- `PUT /api/admin/users/{id}/role` - Update user role
- `DELETE /api/admin/users/{id}` - Delete/deactivate user
- `GET /api/admin/users/search` - Search users by email/name/role
- `GET /api/admin/stats` - Get system statistics
- `GET /api/admin/health` - Get all services health status

### 2. Admin Service (NEW)
**File:** `user-service/src/main/java/com/fooddelivery/user_service/service/AdminService.java`

**Methods:**
- `getAllUsers(int page, int size)` - Paginated user list
- `getUserById(Long id)` - Get user details
- `updateUserRole(Long id, Role newRole)` - Change user role
- `deleteUser(Long id)` - Soft delete user
- `searchUsers(String query, Role role)` - Search functionality
- `getSystemStats()` - Aggregate statistics
- `getServicesHealth()` - Check all services via Eureka

### 3. DTOs (NEW)
**Files:**
- `user-service/src/main/java/com/fooddelivery/user_service/dto/UpdateRoleRequest.java`
- `user-service/src/main/java/com/fooddelivery/user_service/dto/SystemStatsResponse.java`
- `user-service/src/main/java/com/fooddelivery/user_service/dto/ServiceHealthResponse.java`
- `user-service/src/main/java/com/fooddelivery/user_service/dto/UserListResponse.java`

### 4. Security Configuration (MODIFY)
**File:** `user-service/src/main/java/com/fooddelivery/user_service/SecurityConfig.java`

**Changes:**
- Add role-based authorization
- Protect admin endpoints with `@PreAuthorize("hasRole('ADMIN')")`
- Allow admin endpoints only for ADMIN role

### 5. API Gateway Routes (MODIFY)
**File:** `api-gateway/src/main/resources/application.yml`

**Changes:**
- Add route for `/api/admin/**` → User Service
- Ensure JWT validation for admin routes

### 6. Data Seeder (MODIFY)
**File:** `user-service/src/main/java/com/fooddelivery/user_service/DataSeeder.java`

**Changes:**
- Create default admin user on startup
- Email: admin@fooddel.com
- Password: admin123 (hashed)
- Role: ADMIN

## Implementation Steps

### Step 1: Create DTOs
### Step 2: Create AdminService
### Step 3: Create AdminController
### Step 4: Update SecurityConfig
### Step 5: Update API Gateway
### Step 6: Update DataSeeder
### Step 7: Test Admin Endpoints

## Testing Checklist

- [ ] Admin can view all users
- [ ] Admin can change user roles
- [ ] Admin can delete users
- [ ] Admin can search users
- [ ] Admin can view system statistics
- [ ] Admin can check service health
- [ ] Non-admin users cannot access admin endpoints
- [ ] JWT validation works for admin routes

## API Examples

```bash
# Login as admin
POST /api/auth/login
{
  "email": "admin@fooddel.com",
  "password": "admin123"
}

# Get all users (admin only)
GET /api/admin/users?page=0&size=20
Authorization: Bearer <admin-jwt-token>

# Update user role (admin only)
PUT /api/admin/users/5/role
Authorization: Bearer <admin-jwt-token>
{
  "role": "OWNER"
}

# Get system stats (admin only)
GET /api/admin/stats
Authorization: Bearer <admin-jwt-token>
```

## Security Notes

1. All admin endpoints require ADMIN role
2. JWT token must contain role information
3. API Gateway validates JWT before routing
4. User service validates role on each admin endpoint
5. Audit logging recommended for admin actions

## Next Steps After Implementation

1. Add audit logging for admin actions
2. Add email notifications for role changes
3. Add admin activity dashboard
4. Add bulk user operations
5. Add user export functionality


