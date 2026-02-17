# Setup Owner Test Data
# This script creates a test restaurant and menu items for the owner user

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Food Delivery - Owner Data Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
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

# Check if setup file exists
if (-not (Test-Path "setup-owner-data.sql")) {
    Write-Host "❌ setup-owner-data.sql file not found!" -ForegroundColor Red
    exit 1
}

# Run the SQL script
Write-Host "Creating restaurant and menu items..." -ForegroundColor Yellow
Write-Host ""

$result = Get-Content "setup-owner-data.sql" | docker exec -i mysqldb mysql -uroot -proot 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Setup completed successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Restaurant Details:" -ForegroundColor Cyan
    Write-Host "  Name: Bella Italia" -ForegroundColor White
    Write-Host "  Cuisine: Italian" -ForegroundColor White
    Write-Host "  Menu Items: 12 items" -ForegroundColor White
    Write-Host ""
    Write-Host "You can now:" -ForegroundColor Cyan
    Write-Host "  1. Login as owner: owner@fooddel.com" -ForegroundColor White
    Write-Host "  2. View your restaurant in the Restaurants page" -ForegroundColor White
    Write-Host "  3. Manage orders in the Orders page" -ForegroundColor White
    Write-Host "  4. View menu items in the Menu page" -ForegroundColor White
    Write-Host ""
} else {
    Write-Host "❌ Setup failed!" -ForegroundColor Red
    Write-Host $result -ForegroundColor Red
    exit 1
}

# Verify the data
Write-Host "Verifying data..." -ForegroundColor Yellow
Write-Host ""

docker exec -i mysqldb mysql -uroot -proot -e "SELECT CONCAT('Restaurant: ', r.name, ' | Menu Items: ', COUNT(m.id)) as info FROM restaurant_db.restaurants r LEFT JOIN restaurant_db.menu_items m ON r.restaurant_id = m.restaurant_id WHERE r.owner_id = (SELECT id FROM user_db.users WHERE email = 'owner@fooddel.com') GROUP BY r.id, r.name;" 2>$null

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Setup Complete! 🎉" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "  1. Open http://localhost:3000/login" -ForegroundColor White
Write-Host "  2. Login as: owner@fooddel.com / password" -ForegroundColor White
Write-Host "  3. Navigate to Restaurants or Orders page" -ForegroundColor White
Write-Host ""
