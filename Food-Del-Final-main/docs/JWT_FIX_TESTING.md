# JWT Fix Testing Guide

## Issue
The JWT token you're currently using was generated BEFORE the fix was applied. It still contains Integer-typed userId claims, which is why you're still seeing 500 errors.

## Solution
You need to log out and log back in to get a NEW JWT token with String-typed userId claims.

## Steps to Test

### 1. Clear Old Token
In your browser at http://localhost:3000:
- Open Developer Tools (F12)
- Go to Application tab → Local Storage → http://localhost:3000
- Delete the `token` or `auth` entry (or clear all local storage)
- Refresh the page

### 2. Login Again
- Go to http://localhost:3000
- Click "Login" or navigate to login page
- Use test account:
  - Email: `customer@food.com`
  - Password: `customer123`

### 3. Verify Fix
After logging in, the restaurants page should load successfully without 500 errors.

You can verify in the browser console:
- ✅ No more "500 Internal Server Error" for `/api/restaurants`
- ✅ Restaurants data loads successfully
- ✅ No JWT parsing errors in backend logs

### 4. Check Backend Logs (Optional)
```bash
docker logs restaurant-service --tail 20
```

You should see:
- ✅ "User context set - ID: X, Email: customer@food.com, Role: CUSTOMER"
- ❌ NO "JWT parsing error" messages

## What Changed

### Before Fix
```java
// User Service generated tokens with Integer userId
.claim("userId", userId)  // userId is Long, stored as Integer in JWT
```

### After Fix
```java
// User Service now generates tokens with String userId
.claim("userId", String.valueOf(userId))  // Converted to String
```

## Frontend Fix Applied
Also fixed the React key warning in FilterPanel.jsx by wrapping each filter in a Box with a unique key prop.

## Summary
- ✅ JWT fix applied to user-service
- ✅ User-service rebuilt and restarted
- ✅ FilterPanel key warning fixed
- 🔄 **ACTION REQUIRED**: Log out and log back in to get new token
