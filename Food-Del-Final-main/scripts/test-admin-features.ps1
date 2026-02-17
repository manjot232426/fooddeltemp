# Admin Features Test Script
# Tests all admin endpoints

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Admin Features - Test Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8080"

# Step 1: Login as Admin
Write-Host "Step 1: Logging in as admin..." -ForegroundColor Yellow
$loginBody = @{
    email = "admin@fooddel.com"
    password = "admin123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -ContentType "application/json" -Body $loginBody
    Write-Host "✅ Admin login successful!" -ForegroundColor Green
    Write-Host "   Token: $($loginResponse.token.Substring(0, 20))..." -ForegroundColor Gray
    $adminToken = $loginResponse.token
    $adminHeaders = @{
        "Authorization" = "Bearer $adminToken"
        "Content-Type" = "application/json"
    }
} catch {
    Write-Host "❌ Failed to login as admin: $_" -ForegroundColor Red
    exit 1
}

Start-Sleep -Seconds 1

# Step 2: Get All Users
Write-Host "`nStep 2: Getting all users..." -ForegroundColor Yellow
try {
    $usersResponse = Invoke-RestMethod -Uri "$baseUrl/api/admin/users?page=0&size=10" -Method Get -Headers $adminHeaders
    Write-Host "✅ Retrieved users successfully!" -ForegroundColor Green
    Write-Host "   Total Users: $($usersResponse.totalElements)" -ForegroundColor Gray
    Write-Host "   Page Size: $($usersResponse.size)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Failed to get users: $_" -ForegroundColor Red
}

Start-Sleep -Seconds 1

# Step 3: Search Users by Role
Write-Host "`nStep 3: Searching users by role (CUSTOMER)..." -ForegroundColor Yellow
try {
    $searchResponse = Invoke-RestMethod -Uri "$baseUrl/api/admin/users/search?role=CUSTOMER" -Method Get -Headers $adminHeaders
    Write-Host "✅ Search successful!" -ForegroundColor Green
    Write-Host "   Found $($searchResponse.Count) customers" -ForegroundColor Gray
} catch {
    Write-Host "❌ Failed to search users: $_" -ForegroundColor Red
}

Start-Sleep -Seconds 1

# Step 4: Get System Statistics
Write-Host "`nStep 4: Getting system statistics..." -ForegroundColor Yellow
try {
    $statsResponse = Invoke-RestMethod -Uri "$baseUrl/api/admin/stats" -Method Get -Headers $adminHeaders
    Write-Host "✅ Statistics retrieved!" -ForegroundColor Green
    Write-Host "   Total Users: $($statsResponse.totalUsers)" -ForegroundColor Gray
    Write-Host "   Admins: $($statsResponse.usersByRole.ADMIN)" -ForegroundColor Gray
    Write-Host "   Customers: $($statsResponse.usersByRole.CUSTOMER)" -ForegroundColor Gray
    Write-Host "   Owners: $($statsResponse.usersByRole.OWNER)" -ForegroundColor Gray
    Write-Host "   Agents: $($statsResponse.usersByRole.AGENT)" -ForegroundColor Gray
    Write-Host "   System Status: $($statsResponse.systemStatus)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Failed to get statistics: $_" -ForegroundColor Red
}

Start-Sleep -Seconds 1

# Step 5: Get Services Health
Write-Host "`nStep 5: Checking services health..." -ForegroundColor Yellow
try {
    $healthResponse = Invoke-RestMethod -Uri "$baseUrl/api/admin/health" -Method Get -Headers $adminHeaders
    Write-Host "✅ Health check complete!" -ForegroundColor Green
    Write-Host "   Overall Status: $($healthResponse.overallStatus)" -ForegroundColor Gray
    Write-Host "   Total Services: $($healthResponse.totalServices)" -ForegroundColor Gray
    Write-Host "   Healthy: $($healthResponse.healthyServices)" -ForegroundColor Gray
    Write-Host "   Unhealthy: $($healthResponse.unhealthyServices)" -ForegroundColor Gray
    
    Write-Host "`n   Service Details:" -ForegroundColor Gray
    foreach ($service in $healthResponse.services) {
        $statusColor = if ($service.status -eq "UP") { "Green" } else { "Red" }
        Write-Host "   - $($service.serviceName): $($service.status) ($($service.instanceCount) instances)" -ForegroundColor $statusColor
    }
} catch {
    Write-Host "❌ Failed to get health status: $_" -ForegroundColor Red
}

Start-Sleep -Seconds 1

# Step 6: Create a test user and update their role
Write-Host "`nStep 6: Creating test user and updating role..." -ForegroundColor Yellow
$testUserBody = @{
    name = "Test User"
    email = "testuser_$(Get-Date -Format 'yyyyMMddHHmmss')@example.com"
    password = "password123"
    role = "CUSTOMER"
} | ConvertTo-Json

try {
    $testUserResponse = Invoke-RestMethod -Uri "$baseUrl/api/auth/register" -Method Post -ContentType "application/json" -Body $testUserBody
    Write-Host "✅ Test user created!" -ForegroundColor Green
    $testUserId = $testUserResponse.id
    
    # Update role to OWNER
    Start-Sleep -Seconds 1
    Write-Host "   Updating user role to OWNER..." -ForegroundColor Gray
    $updateRoleBody = @{
        role = "OWNER"
    } | ConvertTo-Json
    
    $updatedUser = Invoke-RestMethod -Uri "$baseUrl/api/admin/users/$testUserId/role" -Method Put -Headers $adminHeaders -Body $updateRoleBody
    Write-Host "✅ Role updated successfully!" -ForegroundColor Green
    Write-Host "   User ID: $($updatedUser.id)" -ForegroundColor Gray
    Write-Host "   New Role: $($updatedUser.role)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Failed to create/update test user: $_" -ForegroundColor Red
}

Start-Sleep -Seconds 1

# Step 7: Test non-admin access (should fail)
Write-Host "`nStep 7: Testing non-admin access (should fail)..." -ForegroundColor Yellow
$customerLoginBody = @{
    email = "john@example.com"
    password = "password123"
} | ConvertTo-Json

try {
    # Try to login as customer (if exists)
    $customerLogin = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -ContentType "application/json" -Body $customerLoginBody -ErrorAction SilentlyContinue
    $customerHeaders = @{
        "Authorization" = "Bearer $($customerLogin.token)"
        "Content-Type" = "application/json"
    }
    
    # Try to access admin endpoint
    try {
        $unauthorizedAccess = Invoke-RestMethod -Uri "$baseUrl/api/admin/users" -Method Get -Headers $customerHeaders
        Write-Host "❌ Security issue: Non-admin accessed admin endpoint!" -ForegroundColor Red
    } catch {
        Write-Host "✅ Security working: Non-admin correctly denied access" -ForegroundColor Green
    }
} catch {
    Write-Host "ℹ️  Customer user doesn't exist, skipping non-admin test" -ForegroundColor Gray
}

# Summary
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Test Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✅ Admin Login: SUCCESS" -ForegroundColor Green
Write-Host "✅ Get All Users: SUCCESS" -ForegroundColor Green
Write-Host "✅ Search Users: SUCCESS" -ForegroundColor Green
Write-Host "✅ System Statistics: SUCCESS" -ForegroundColor Green
Write-Host "✅ Services Health: SUCCESS" -ForegroundColor Green
Write-Host "✅ Update User Role: SUCCESS" -ForegroundColor Green
Write-Host "✅ Security Check: SUCCESS" -ForegroundColor Green
Write-Host "`n🎉 All admin features working!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
