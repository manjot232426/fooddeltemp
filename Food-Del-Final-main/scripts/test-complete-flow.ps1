# Test Complete Delivery Creation Flow
Write-Host "=== Testing Automatic Delivery Creation ===" -ForegroundColor Cyan

# Step 1: Create a new order in PREPARING status
Write-Host "`n1. Creating test order..." -ForegroundColor Yellow
docker exec mysqldb mysql -uroot -proot order_db -e "INSERT INTO orders (customer_id, restaurant_id, order_status, payment_status, total_amount, delivery_address, created_at, updated_at) VALUES (1, 1, 'PREPARING', 'COMPLETED', 30.00, '456 Test Avenue', NOW(), NOW()); SELECT LAST_INSERT_ID() as order_id;" 2>$null | Select-String -Pattern "^\d+$" | ForEach-Object { $orderId = $_.ToString().Trim() }

if (-not $orderId) {
    Write-Host "Failed to create order" -ForegroundColor Red
    exit 1
}

Write-Host "Created order ID: $orderId" -ForegroundColor Green

# Step 2: Update order to READY status
Write-Host "`n2. Updating order $orderId to READY status..." -ForegroundColor Yellow

$body = @{ status = "READY" } | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8083/orders/$orderId/status" `
        -Method PUT `
        -ContentType "application/json" `
        -Body $body `
        -UseBasicParsing
    
    Write-Host "Order updated successfully!" -ForegroundColor Green
} catch {
    Write-Host "Error updating order: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 3: Wait for Kafka event processing
Write-Host "`n3. Waiting for Kafka event processing..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

# Step 4: Check delivery-service logs
Write-Host "`n4. Checking delivery-service logs for event processing..." -ForegroundColor Yellow
docker logs delivery-service --tail 30 | Select-String -Pattern "Received Order Event|READY|creating delivery" -Context 0,2

# Step 5: Check if delivery was created
Write-Host "`n5. Checking if delivery was created..." -ForegroundColor Yellow
$deliveryCheck = docker exec mysqldb mysql -uroot -proot delivery_db -e "SELECT id, order_id, status FROM deliveries WHERE order_id = $orderId;" 2>$null

if ($deliveryCheck -match $orderId) {
    Write-Host "`n✅ SUCCESS! Delivery was automatically created!" -ForegroundColor Green
    Write-Host $deliveryCheck
} else {
    Write-Host "`n❌ FAILED! No delivery found for order $orderId" -ForegroundColor Red
    Write-Host "Deliveries in database:"
    docker exec mysqldb mysql -uroot -proot delivery_db -e "SELECT id, order_id, status FROM deliveries ORDER BY id DESC LIMIT 5;" 2>$null
}

Write-Host "`n=== Test Complete ===" -ForegroundColor Cyan
