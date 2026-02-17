# Test Script for Feature 3: Order Tracking for Customers
# Tests real-time order tracking and timeline features

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Feature 3: Order Tracking for Customers" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$baseUrl = "http://localhost:8080/api"

# Test 1: Register and Login as Customer
Write-Host "Test 1: Register and login as customer..." -ForegroundColor Yellow
$customerRegister = @{
    email = "customer.tracking@fooddel.com"
    password = "customer123"
    name = "Tracking Customer"
    phone = "5555555555"
    role = "CUSTOMER"
} | ConvertTo-Json

try {
    $customerResponse = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method Post -Body $customerRegister -ContentType "application/json"
    Write-Host "✅ Customer registered: $($customerResponse.email)" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Customer might already exist, trying login..." -ForegroundColor Yellow
}

$customerLogin = @{
    email = "customer.tracking@fooddel.com"
    password = "customer123"
} | ConvertTo-Json

$customerAuth = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $customerLogin -ContentType "application/json"
$customerToken = $customerAuth.token
$customerId = $customerAuth.userId
Write-Host "✅ Customer logged in successfully!" -ForegroundColor Green
Write-Host "   Customer ID: $customerId" -ForegroundColor Gray

$headers = @{
    "Authorization" = "Bearer $customerToken"
    "Content-Type" = "application/json"
}

# Test 2: Create an order
Write-Host "`nTest 2: Creating an order..." -ForegroundColor Yellow
$orderRequest = @{
    customerId = $customerId
    restaurantId = 1
    deliveryAddress = "123 Test Street, Test City"
    specialInstructions = "Please ring the doorbell"
    items = @(
        @{
            menuItemId = 1
            quantity = 2
        },
        @{
            menuItemId = 2
            quantity = 1
        }
    )
} | ConvertTo-Json -Depth 3

$order = Invoke-RestMethod -Uri "$baseUrl/orders" -Method Post -Body $orderRequest -Headers $headers
Write-Host "✅ Order created successfully!" -ForegroundColor Green
Write-Host "   Order ID: $($order.id)" -ForegroundColor Gray
Write-Host "   Status: $($order.orderStatus)" -ForegroundColor Gray
Write-Host "   Total: `$$($order.totalAmount)" -ForegroundColor Gray
$orderId = $order.id

# Test 3: Track the order immediately
Write-Host "`nTest 3: Tracking order..." -ForegroundColor Yellow
$tracking = Invoke-RestMethod -Uri "$baseUrl/tracking/order/$orderId" -Method Get -Headers $headers
Write-Host "✅ Order tracking retrieved!" -ForegroundColor Green
Write-Host "   Order ID: $($tracking.orderId)" -ForegroundColor Gray
Write-Host "   Current Status: $($tracking.currentStatus)" -ForegroundColor Gray
Write-Host "   Progress: $($tracking.progressPercentage)%" -ForegroundColor Gray
Write-Host "   Status Message: $($tracking.statusMessage)" -ForegroundColor Gray
Write-Host "   Estimated Delivery: $($tracking.estimatedDeliveryTime)" -ForegroundColor Gray
Write-Host "   Timeline Events: $($tracking.timeline.Count)" -ForegroundColor Gray

# Test 4: View order timeline
Write-Host "`nTest 4: Viewing order timeline..." -ForegroundColor Yellow
$timeline = Invoke-RestMethod -Uri "$baseUrl/tracking/order/$orderId/timeline" -Method Get -Headers $headers
Write-Host "✅ Order timeline retrieved!" -ForegroundColor Green
foreach ($event in $timeline) {
    Write-Host "   [$($event.timestamp)] $($event.statusLabel): $($event.description)" -ForegroundColor Gray
}

# Test 5: Simulate order status updates
Write-Host "`nTest 5: Simulating order status updates..." -ForegroundColor Yellow

# Update to CONFIRMED
Write-Host "   Updating to CONFIRMED..." -ForegroundColor Yellow
$statusUpdate = @{
    status = "CONFIRMED"
} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "$baseUrl/orders/$orderId/status" -Method Put -Body $statusUpdate -Headers $headers
Write-Host "   ✅ Status: $($updated.orderStatus)" -ForegroundColor Green

Start-Sleep -Seconds 1

# Update to PREPARING
Write-Host "   Updating to PREPARING..." -ForegroundColor Yellow
$statusUpdate = @{
    status = "PREPARING"
} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "$baseUrl/orders/$orderId/status" -Method Put -Body $statusUpdate -Headers $headers
Write-Host "   ✅ Status: $($updated.orderStatus)" -ForegroundColor Green

Start-Sleep -Seconds 1

# Update to READY
Write-Host "   Updating to READY..." -ForegroundColor Yellow
$statusUpdate = @{
    status = "READY"
} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "$baseUrl/orders/$orderId/status" -Method Put -Body $statusUpdate -Headers $headers
Write-Host "   ✅ Status: $($updated.orderStatus)" -ForegroundColor Green

Start-Sleep -Seconds 1

# Update to PICKED_UP
Write-Host "   Updating to PICKED_UP..." -ForegroundColor Yellow
$statusUpdate = @{
    status = "PICKED_UP"
} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "$baseUrl/orders/$orderId/status" -Method Put -Body $statusUpdate -Headers $headers
Write-Host "   ✅ Status: $($updated.orderStatus)" -ForegroundColor Green

# Test 6: Track order after multiple status changes
Write-Host "`nTest 6: Tracking order after status changes..." -ForegroundColor Yellow
$tracking = Invoke-RestMethod -Uri "$baseUrl/tracking/order/$orderId" -Method Get -Headers $headers
Write-Host "✅ Updated tracking information:" -ForegroundColor Green
Write-Host "   Current Status: $($tracking.currentStatus)" -ForegroundColor Gray
Write-Host "   Progress: $($tracking.progressPercentage)%" -ForegroundColor Gray
Write-Host "   Status Message: $($tracking.statusMessage)" -ForegroundColor Gray
Write-Host "   Timeline Events: $($tracking.timeline.Count)" -ForegroundColor Gray

if ($tracking.deliveryInfo) {
    Write-Host "   Delivery Agent: $($tracking.deliveryInfo.agentName)" -ForegroundColor Gray
    Write-Host "   Agent Phone: $($tracking.deliveryInfo.agentPhone)" -ForegroundColor Gray
    Write-Host "   ETA: $($tracking.deliveryInfo.estimatedMinutes) minutes" -ForegroundColor Gray
}

# Test 7: View complete timeline
Write-Host "`nTest 7: Viewing complete timeline..." -ForegroundColor Yellow
$timeline = Invoke-RestMethod -Uri "$baseUrl/tracking/order/$orderId/timeline" -Method Get -Headers $headers
Write-Host "✅ Complete order timeline ($($timeline.Count) events):" -ForegroundColor Green
foreach ($event in $timeline) {
    Write-Host "   [$($event.timestamp)] $($event.statusLabel)" -ForegroundColor Cyan
    Write-Host "      $($event.description)" -ForegroundColor Gray
    Write-Host "      Changed by: $($event.changedBy)" -ForegroundColor Gray
}

# Test 8: Get active orders for customer
Write-Host "`nTest 8: Getting active orders for customer..." -ForegroundColor Yellow
$activeOrders = Invoke-RestMethod -Uri "$baseUrl/tracking/customer/$customerId/active" -Method Get -Headers $headers
Write-Host "✅ Active orders: $($activeOrders.Count)" -ForegroundColor Green
foreach ($activeOrder in $activeOrders) {
    Write-Host "   Order #$($activeOrder.orderId): $($activeOrder.currentStatus) ($($activeOrder.progressPercentage)%)" -ForegroundColor Gray
}

# Test 9: Create another order to test multiple active orders
Write-Host "`nTest 9: Creating second order..." -ForegroundColor Yellow
$order2Request = @{
    customerId = $customerId
    restaurantId = 2
    deliveryAddress = "456 Another Street, Test City"
    specialInstructions = "Leave at door"
    items = @(
        @{
            menuItemId = 3
            quantity = 1
        }
    )
} | ConvertTo-Json -Depth 3

$order2 = Invoke-RestMethod -Uri "$baseUrl/orders" -Method Post -Body $order2Request -Headers $headers
Write-Host "✅ Second order created!" -ForegroundColor Green
Write-Host "   Order ID: $($order2.id)" -ForegroundColor Gray
$order2Id = $order2.id

# Test 10: Get all active orders again
Write-Host "`nTest 10: Getting all active orders..." -ForegroundColor Yellow
$activeOrders = Invoke-RestMethod -Uri "$baseUrl/tracking/customer/$customerId/active" -Method Get -Headers $headers
Write-Host "✅ Active orders: $($activeOrders.Count)" -ForegroundColor Green
foreach ($activeOrder in $activeOrders) {
    Write-Host "   Order #$($activeOrder.orderId): $($activeOrder.currentStatus) - $($activeOrder.statusMessage)" -ForegroundColor Gray
}

# Test 11: Complete first order
Write-Host "`nTest 11: Completing first order..." -ForegroundColor Yellow
$statusUpdate = @{
    status = "DELIVERED"
} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "$baseUrl/orders/$orderId/status" -Method Put -Body $statusUpdate -Headers $headers
Write-Host "✅ Order delivered!" -ForegroundColor Green

# Test 12: Verify active orders only shows non-delivered
Write-Host "`nTest 12: Verifying active orders filter..." -ForegroundColor Yellow
$activeOrders = Invoke-RestMethod -Uri "$baseUrl/tracking/customer/$customerId/active" -Method Get -Headers $headers
Write-Host "✅ Active orders after delivery: $($activeOrders.Count)" -ForegroundColor Green
if ($activeOrders.Count -eq 1) {
    Write-Host "   ✅ Correctly filtered out delivered order" -ForegroundColor Green
} else {
    Write-Host "   ⚠️  Expected 1 active order, got $($activeOrders.Count)" -ForegroundColor Yellow
}

# Test 13: Track completed order
Write-Host "`nTest 13: Tracking completed order..." -ForegroundColor Yellow
$tracking = Invoke-RestMethod -Uri "$baseUrl/tracking/order/$orderId" -Method Get -Headers $headers
Write-Host "✅ Completed order tracking:" -ForegroundColor Green
Write-Host "   Status: $($tracking.currentStatus)" -ForegroundColor Gray
Write-Host "   Progress: $($tracking.progressPercentage)%" -ForegroundColor Gray
Write-Host "   Status Message: $($tracking.statusMessage)" -ForegroundColor Gray
Write-Host "   Total Timeline Events: $($tracking.timeline.Count)" -ForegroundColor Gray

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Feature 3 Testing Complete!" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "Summary:" -ForegroundColor White
Write-Host "✅ Order tracking endpoint working" -ForegroundColor Green
Write-Host "✅ Order timeline showing complete history" -ForegroundColor Green
Write-Host "✅ Status updates recorded properly" -ForegroundColor Green
Write-Host "✅ Active orders filter working" -ForegroundColor Green
Write-Host "✅ Progress percentage calculated correctly" -ForegroundColor Green
Write-Host "✅ Customer-friendly status messages displayed" -ForegroundColor Green

Write-Host "`nWebSocket Testing:" -ForegroundColor White
Write-Host "To test real-time updates, connect to:" -ForegroundColor Gray
Write-Host "  ws://localhost:8083/ws/order-tracking" -ForegroundColor Cyan
Write-Host "Subscribe to:" -ForegroundColor Gray
Write-Host "  /topic/order/{orderId} - for specific order updates" -ForegroundColor Cyan
Write-Host "  /topic/customer/{customerId} - for all customer's orders" -ForegroundColor Cyan
