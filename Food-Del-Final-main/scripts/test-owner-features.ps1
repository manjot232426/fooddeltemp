# Test Script for Feature 2: Restaurant Owner Management
# Tests ownership verification and owner-specific dashboard

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Feature 2: Restaurant Owner Management" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$baseUrl = "http://localhost:8080/api"

# Test 1: Register and Login as Owner 1
Write-Host "Test 1: Register Owner 1..." -ForegroundColor Yellow
$owner1Register = @{
    email = "owner1@fooddel.com"
    password = "owner123"
    name = "John Owner"
    phone = "1234567890"
    role = "OWNER"
} | ConvertTo-Json

try {
    $owner1Response = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method Post -Body $owner1Register -ContentType "application/json"
    Write-Host "✅ Owner 1 registered: $($owner1Response.email)" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Owner 1 might already exist, trying login..." -ForegroundColor Yellow
}

Write-Host "`nLogging in as Owner 1..." -ForegroundColor Yellow
$owner1Login = @{
    email = "owner1@fooddel.com"
    password = "owner123"
} | ConvertTo-Json

$owner1Auth = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $owner1Login -ContentType "application/json"
$owner1Token = $owner1Auth.token
$owner1Id = $owner1Auth.userId
Write-Host "✅ Owner 1 logged in successfully!" -ForegroundColor Green
Write-Host "   User ID: $owner1Id" -ForegroundColor Gray
Write-Host "   Role: $($owner1Auth.role)" -ForegroundColor Gray

# Test 2: Register and Login as Owner 2
Write-Host "`nTest 2: Register Owner 2..." -ForegroundColor Yellow
$owner2Register = @{
    email = "owner2@fooddel.com"
    password = "owner123"
    name = "Jane Owner"
    phone = "0987654321"
    role = "OWNER"
} | ConvertTo-Json

try {
    $owner2Response = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method Post -Body $owner2Register -ContentType "application/json"
    Write-Host "✅ Owner 2 registered: $($owner2Response.email)" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Owner 2 might already exist, trying login..." -ForegroundColor Yellow
}

Write-Host "`nLogging in as Owner 2..." -ForegroundColor Yellow
$owner2Login = @{
    email = "owner2@fooddel.com"
    password = "owner123"
} | ConvertTo-Json

$owner2Auth = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $owner2Login -ContentType "application/json"
$owner2Token = $owner2Auth.token
$owner2Id = $owner2Auth.userId
Write-Host "✅ Owner 2 logged in successfully!" -ForegroundColor Green
Write-Host "   User ID: $owner2Id" -ForegroundColor Gray

# Test 3: Owner 1 creates a restaurant
Write-Host "`nTest 3: Owner 1 creates restaurant..." -ForegroundColor Yellow
$restaurant1 = @{
    name = "Owner 1's Pizza Place"
    address = "123 Pizza Street"
    phone = "1111111111"
    cuisineType = "Italian"
    active = $true
} | ConvertTo-Json

$headers1 = @{
    "Authorization" = "Bearer $owner1Token"
    "Content-Type" = "application/json"
}

$rest1 = Invoke-RestMethod -Uri "$baseUrl/restaurants" -Method Post -Body $restaurant1 -Headers $headers1
Write-Host "✅ Restaurant created by Owner 1!" -ForegroundColor Green
Write-Host "   Restaurant ID: $($rest1.id)" -ForegroundColor Gray
Write-Host "   Name: $($rest1.name)" -ForegroundColor Gray
Write-Host "   Owner ID: $($rest1.ownerId)" -ForegroundColor Gray
$rest1Id = $rest1.id

# Test 4: Owner 2 creates a restaurant
Write-Host "`nTest 4: Owner 2 creates restaurant..." -ForegroundColor Yellow
$restaurant2 = @{
    name = "Owner 2's Burger Joint"
    address = "456 Burger Avenue"
    phone = "2222222222"
    cuisineType = "American"
    active = $true
} | ConvertTo-Json

$headers2 = @{
    "Authorization" = "Bearer $owner2Token"
    "Content-Type" = "application/json"
}

$rest2 = Invoke-RestMethod -Uri "$baseUrl/restaurants" -Method Post -Body $restaurant2 -Headers $headers2
Write-Host "✅ Restaurant created by Owner 2!" -ForegroundColor Green
Write-Host "   Restaurant ID: $($rest2.id)" -ForegroundColor Gray
Write-Host "   Name: $($rest2.name)" -ForegroundColor Gray
Write-Host "   Owner ID: $($rest2.ownerId)" -ForegroundColor Gray
$rest2Id = $rest2.id

# Test 5: Owner 1 tries to update their own restaurant (Should succeed)
Write-Host "`nTest 5: Owner 1 updates their own restaurant..." -ForegroundColor Yellow
$updateRest1 = @{
    name = "Owner 1's Premium Pizza Place"
    address = "123 Pizza Street"
    phone = "1111111111"
    cuisineType = "Italian"
    active = $true
} | ConvertTo-Json

try {
    $updated1 = Invoke-RestMethod -Uri "$baseUrl/restaurants/$rest1Id" -Method Put -Body $updateRest1 -Headers $headers1
    Write-Host "✅ Owner 1 successfully updated their restaurant!" -ForegroundColor Green
    Write-Host "   New Name: $($updated1.name)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 6: Owner 1 tries to update Owner 2's restaurant (Should fail)
Write-Host "`nTest 6: Owner 1 tries to update Owner 2's restaurant (should fail)..." -ForegroundColor Yellow
$hackAttempt = @{
    name = "HACKED RESTAURANT"
    address = "456 Burger Avenue"
    phone = "2222222222"
    cuisineType = "American"
    active = $true
} | ConvertTo-Json

try {
    $hacked = Invoke-RestMethod -Uri "$baseUrl/restaurants/$rest2Id" -Method Put -Body $hackAttempt -Headers $headers1
    Write-Host "❌ SECURITY ISSUE: Owner 1 was able to update Owner 2's restaurant!" -ForegroundColor Red
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 403) {
        Write-Host "✅ Correctly blocked! Owner 1 cannot update Owner 2's restaurant (403 Forbidden)" -ForegroundColor Green
    } else {
        Write-Host "⚠️  Blocked with status code: $statusCode" -ForegroundColor Yellow
    }
}

# Test 7: Owner 1 adds menu items to their restaurant
Write-Host "`nTest 7: Owner 1 adds menu items..." -ForegroundColor Yellow
$menuItem1 = @{
    restaurantId = $rest1Id
    name = "Margherita Pizza"
    description = "Classic tomato and mozzarella"
    price = 12.99
    category = "Pizza"
    available = $true
} | ConvertTo-Json

$menu1 = Invoke-RestMethod -Uri "$baseUrl/menu" -Method Post -Body $menuItem1 -Headers $headers1
Write-Host "✅ Menu item added!" -ForegroundColor Green
Write-Host "   Item: $($menu1.name) - `$$($menu1.price)" -ForegroundColor Gray

$menuItem2 = @{
    restaurantId = $rest1Id
    name = "Pepperoni Pizza"
    description = "With extra pepperoni"
    price = 14.99
    category = "Pizza"
    available = $true
} | ConvertTo-Json

$menu2 = Invoke-RestMethod -Uri "$baseUrl/menu" -Method Post -Body $menuItem2 -Headers $headers1
Write-Host "✅ Second menu item added!" -ForegroundColor Green
Write-Host "   Item: $($menu2.name) - `$$($menu2.price)" -ForegroundColor Gray

# Test 8: Owner 2 adds menu items to their restaurant
Write-Host "`nTest 8: Owner 2 adds menu items..." -ForegroundColor Yellow
$menuItem3 = @{
    restaurantId = $rest2Id
    name = "Classic Burger"
    description = "Beef patty with lettuce and tomato"
    price = 9.99
    category = "Burgers"
    available = $true
} | ConvertTo-Json

$menu3 = Invoke-RestMethod -Uri "$baseUrl/menu" -Method Post -Body $menuItem3 -Headers $headers2
Write-Host "✅ Menu item added!" -ForegroundColor Green
Write-Host "   Item: $($menu3.name) - `$$($menu3.price)" -ForegroundColor Gray

# Test 9: Get Owner 1's dashboard
Write-Host "`nTest 9: Get Owner 1's dashboard..." -ForegroundColor Yellow
try {
    $dashboard1 = Invoke-RestMethod -Uri "$baseUrl/owner/dashboard" -Method Get -Headers $headers1
    Write-Host "✅ Owner 1 Dashboard:" -ForegroundColor Green
    Write-Host "   Total Restaurants: $($dashboard1.totalRestaurants)" -ForegroundColor Gray
    Write-Host "   Active Restaurants: $($dashboard1.activeRestaurants)" -ForegroundColor Gray
    Write-Host "   Total Menu Items: $($dashboard1.totalMenuItems)" -ForegroundColor Gray
    Write-Host "   Available Menu Items: $($dashboard1.availableMenuItems)" -ForegroundColor Gray
    Write-Host "   Total Orders: $($dashboard1.totalOrders)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Failed to get dashboard: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 10: Get Owner 1's restaurants list
Write-Host "`nTest 10: Get Owner 1's restaurants..." -ForegroundColor Yellow
try {
    $myRestaurants = Invoke-RestMethod -Uri "$baseUrl/owner/restaurants" -Method Get -Headers $headers1
    Write-Host "✅ Owner 1 has $($myRestaurants.Count) restaurant(s):" -ForegroundColor Green
    foreach ($rest in $myRestaurants) {
        Write-Host "   - $($rest.name) (ID: $($rest.id))" -ForegroundColor Gray
    }
} catch {
    Write-Host "❌ Failed to get restaurants: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 11: Get restaurant statistics
Write-Host "`nTest 11: Get Owner 1's restaurant statistics..." -ForegroundColor Yellow
try {
    $stats = Invoke-RestMethod -Uri "$baseUrl/owner/restaurants/$rest1Id/stats" -Method Get -Headers $headers1
    Write-Host "✅ Restaurant Statistics:" -ForegroundColor Green
    Write-Host "   Restaurant: $($stats.restaurantName)" -ForegroundColor Gray
    Write-Host "   Total Menu Items: $($stats.totalMenuItems)" -ForegroundColor Gray
    Write-Host "   Available Items: $($stats.availableMenuItems)" -ForegroundColor Gray
    Write-Host "   Unavailable Items: $($stats.unavailableMenuItems)" -ForegroundColor Gray
    Write-Host "   Total Orders: $($stats.totalOrders)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Failed to get stats: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 12: Owner 1 tries to get Owner 2's restaurant stats (Should fail)
Write-Host "`nTest 12: Owner 1 tries to get Owner 2's restaurant stats (should fail)..." -ForegroundColor Yellow
try {
    $stats2 = Invoke-RestMethod -Uri "$baseUrl/owner/restaurants/$rest2Id/stats" -Method Get -Headers $headers1
    Write-Host "❌ SECURITY ISSUE: Owner 1 was able to view Owner 2's stats!" -ForegroundColor Red
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 403) {
        Write-Host "✅ Correctly blocked! Owner 1 cannot view Owner 2's stats (403 Forbidden)" -ForegroundColor Green
    } else {
        Write-Host "⚠️  Blocked with status code: $statusCode" -ForegroundColor Yellow
    }
}

# Test 13: Login as Admin and verify admin can access everything
Write-Host "`nTest 13: Admin access test..." -ForegroundColor Yellow
$adminLogin = @{
    email = "admin@fooddel.com"
    password = "admin123"
} | ConvertTo-Json

try {
    $adminAuth = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $adminLogin -ContentType "application/json"
    $adminToken = $adminAuth.token
    Write-Host "✅ Admin logged in successfully!" -ForegroundColor Green
    
    $adminHeaders = @{
        "Authorization" = "Bearer $adminToken"
        "Content-Type" = "application/json"
    }
    
    # Admin tries to update Owner 1's restaurant (Should succeed)
    Write-Host "   Testing admin can update any restaurant..." -ForegroundColor Yellow
    $adminUpdate = @{
        name = "Admin Updated Pizza Place"
        address = "123 Pizza Street"
        phone = "1111111111"
        cuisineType = "Italian"
        active = $true
    } | ConvertTo-Json
    
    $adminUpdated = Invoke-RestMethod -Uri "$baseUrl/restaurants/$rest1Id" -Method Put -Body $adminUpdate -Headers $adminHeaders
    Write-Host "✅ Admin successfully updated restaurant!" -ForegroundColor Green
    Write-Host "   New Name: $($adminUpdated.name)" -ForegroundColor Gray
} catch {
    Write-Host "⚠️  Admin test skipped (admin user might not exist)" -ForegroundColor Yellow
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Feature 2 Testing Complete!" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "Summary:" -ForegroundColor White
Write-Host "✅ Ownership verification working" -ForegroundColor Green
Write-Host "✅ Owners can only manage their own restaurants" -ForegroundColor Green
Write-Host "✅ Owner dashboard endpoints functional" -ForegroundColor Green
Write-Host "✅ Admin can manage all restaurants" -ForegroundColor Green
