# Quick script to manually create delivery for an order
param(
    [Parameter(Mandatory=$true)]
    [int]$OrderId
)

Write-Host "Creating delivery for order $OrderId..." -ForegroundColor Cyan

# Get order details
$orderInfo = docker exec mysqldb mysql -uroot -proot order_db -e "SELECT delivery_address FROM orders WHERE id = $OrderId;" 2>$null | Select-Object -Skip 1

if (-not $orderInfo) {
    Write-Host "Order $OrderId not found!" -ForegroundColor Red
    exit 1
}

$deliveryAddress = $orderInfo.Trim()

# Create delivery
docker exec mysqldb mysql -uroot -proot delivery_db -e "
INSERT INTO deliveries (order_id, agent_id, pickup_address, delivery_address, status, created_at, updated_at) 
VALUES ($OrderId, 4, 'Restaurant Location', '$deliveryAddress', 'ASSIGNED', NOW(), NOW());
SELECT LAST_INSERT_ID() as delivery_id;
" 2>$null

Write-Host "✅ Delivery created for order $OrderId" -ForegroundColor Green
Write-Host "Agent can now see it in the queue at http://localhost:3000/agent/queue" -ForegroundColor Yellow
