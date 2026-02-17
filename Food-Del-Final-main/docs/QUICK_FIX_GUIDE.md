# Quick Fix Guide - Manual Testing Issues

## Issue Summary
1. ✅ JWT token fix applied (userId now stored as String)
2. ✅ FilterPanel React key warning fixed
3. ⚠️ Old JWT tokens still causing 500 errors
4. ⚠️ Test user passwords unknown

## Immediate Actions Required

### 1. Clear Browser Storage and Re-login
The 500 errors on `/api/restaurants` are because you're using an OLD JWT token (generated before the fix).

**Steps:**
1. Open browser DevTools (F12)
2. Go to Application tab → Local Storage → http://localhost:3000
3. Clear all storage OR delete the `token` key
4. Refresh the page
5. Register a NEW user OR use the test user below

### 2. Use These Test Credentials

**NEW Test User (Created & Verified Working):**
- Email: `testcustomer@food.com`
- Password: `test123`
- Role: CUSTOMER

**Admin User (From DataSeeder):**
- Email: `admin@fooddel.com`
- Password: `admin123`
- Role: ADMIN

**Note:** The other users (customer@food.com, owner@food.com, agent@food.com) have UNKNOWN passwords. They were created before but we don't know their passwords.

### 3. Create Additional Test Users

If you need owner/agent accounts, register them:

```bash
# Register Owner
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Owner","email":"testowner@food.com","password":"test123","role":"OWNER"}'

# Register Agent  
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Agent","email":"testagent@food.com","password":"test123","role":"AGENT"}'
```

### 4. Admin Routes 404 Error

The `/api/admin/users` endpoint returns 404 because admin routes might not be properly configured. This is a separate issue from the JWT problem.

## Verification Steps

After clearing storage and logging in with `testcustomer@food.com` / `test123`:

1. ✅ Login should return 200 with a JWT token
2. ✅ GET `/api/restaurants` should return 200 (not 500)
3. ✅ No more JWT parsing errors in backend logs
4. ✅ No React key warnings in console

## Why This Happened

1. **JWT Issue**: The user-service was generating tokens with Integer userId, but other services expected String. We fixed this, but existing tokens in your browser still have the old format.

2. **Password Issue**: Test users were created at some point with unknown passwords. We created new test users with known passwords.

3. **React Warning**: FilterPanel was missing key props on mapped elements.

## Current Status

- ✅ Backend: JWT fix applied and working
- ✅ Frontend: React warnings fixed
- ⏳ Testing: Waiting for you to clear old tokens and re-login
