# Clear All Dummy/Seed Data
# This script removes all test data while keeping user accounts

Write-Host "========================================" -ForegroundColor Red
Write-Host "  Clear All Dummy Data" -ForegroundColor Red
Write-Host "========================================" -ForegroundColor Red
Write-Host ""
Write-Host "⚠️  WARNING: This will delete ALL data except user accounts!" -ForegroundColor Yellow
Write-Host ""
Write-Host "This will clear:" -ForegroundColor Yellow
Write-Host "  • All deliveries and delivery agents" -ForegroundColor White
Write-Host "  • All orders and order items" -ForegroundColor White
Write-Host "  • All payments" -ForegroundColor White
Write-Host "  • All restaurants and menu items" -ForegroundColor White
Write-Host "  • All agent performance data" -ForegroundColor White
Write-Host ""
Write-Host "This will keep:" -ForegroundColor Green
Write-Host "  • User accounts (customer, owner, agent, admin)" -ForegroundColor White
Write-Host "  • Payment options (system data)" -ForegroundColor White
Write-Host ""

# Ask for confirmation
$confirmation = Read-Host "Are you sure you want to continue? (yes/no)"
if ($confirmation -ne "yes") {
    Write-Host ""
    Write-Host "❌ Operation cancelled" -ForegroundColor Yellow
    exit 0
}

Write-Host ""
Write-Host "Proceeding with data cleanup..." -ForegroundColor Yellow
Write-Host ""

# Check if Docker is running
Write-Host "Checking Docker..." -ForegroundColor Yellow
$dockerRunning = docker ps 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Docker is not running. Please start Docker first." -ForegroundColor Red
    exit 1
}
Write-Host "✓ Docker is running" -ForegroundColor Green
Write-Host ""

# Check if MySQL container is running
Write-Host "Checking MySQL container..." -ForegroundColor Yellow
$mysqlContainer = docker ps --filter "name=mysqldb" --format "{{.Names}}" 2>$null
if ([string]::IsNullOrEmpty($mysqlContainer)) {
    Write-Host "❌ MySQL container is not running." -ForegroundColor Red
    Write-Host "   Starting MySQL container..." -ForegroundColor Yellow
    docker-compose up -d mysqldb
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ Failed to start MySQL container" -ForegroundColor Red
        exit 1
    }
    Write-Host "   Waiting for MySQL to be ready..." -ForegroundColor Yellow
    Start-Sleep -Seconds 15
}
Write-Host "✓ MySQL container is running" -ForegroundColor Green
Write-Host ""

# Check if clear script exists
if (-not (Test-Path "clear-all-data.sql")) {
    Write-Host "❌ clear-all-data.sql file not found!" -ForegroundColor Red
    exit 1
}

# Show current data counts before clearing
Write-Host "Current data counts:" -ForegroundColor Cyan
Write-Host ""

docker exec -i mysqldb mysql -uroot -proot -t -e "SELECT 'Deliveries' as table_name, COUNT(*) as count FROM delivery_db.deliveries UNION ALL SELECT 'Orders', COUNT(*) FROM order_db.orders UNION ALL SELECT 'Payments', COUNT(*) FROM payment_db.payments UNION ALL SELECT 'Restaurants', COUNT(*) FROM restaurant_db.restaurants UNION ALL SELECT 'Menu Items', COUNT(*) FROM restaurant_db.menu_items UNION ALL SELECT 'Users', COUNT(*) FROM user_db.users;" 2>$null
Write-Host ""

# Run the clear script
Write-Host "Clearing all data..." -ForegroundColor Yellow
Write-Host ""

$result = Get-Content "clear-all-data.sql" | docker exec -i mysqldb mysql -uroot -proot 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ All data cleared successfully!" -ForegroundColor Green
    Write-Host ""
    
    # Show final counts
    Write-Host "Final data counts:" -ForegroundColor Cyan
    Write-Host ""
    docker exec -i mysqldb mysql -uroot -proot -t -e "SELECT 'Deliveries' as table_name, COUNT(*) as count FROM delivery_db.deliveries UNION ALL SELECT 'Orders', COUNT(*) FROM order_db.orders UNION ALL SELECT 'Payments', COUNT(*) FROM payment_db.payments UNION ALL SELECT 'Restaurants', COUNT(*) FROM restaurant_db.restaurants UNION ALL SELECT 'Menu Items', COUNT(*) FROM restaurant_db.menu_items UNION ALL SELECT 'Users', COUNT(*) FROM user_db.users;" 2>$null
    Write-Host ""
    
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  Cleanup Complete! ✓" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Your database is now clean and ready for fresh data!" -ForegroundColor White
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Yellow
    Write-Host "  1. Run .\setup-owner-data.ps1 to create test restaurant" -ForegroundColor White
    Write-Host "  2. Login and start testing with clean data" -ForegroundColor White
    Write-Host ""
} else {
    Write-Host "❌ Cleanup failed!" -ForegroundColor Red
    Write-Host $result -ForegroundColor Red
    exit 1
}
