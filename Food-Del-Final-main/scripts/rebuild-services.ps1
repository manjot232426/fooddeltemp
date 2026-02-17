# Rebuild and Restart Services After Disabling Data Seeders

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Rebuild Services" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Build restaurant service
Write-Host "Building restaurant-service..." -ForegroundColor Yellow
cd restaurant-service
mvn clean package -DskipTests 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "restaurant-service built successfully" -ForegroundColor Green
} else {
    Write-Host "restaurant-service build failed" -ForegroundColor Red
    cd ..
    exit 1
}
cd ..

# Build delivery service
Write-Host "Building delivery-service..." -ForegroundColor Yellow
cd delivery-service
mvn clean package -DskipTests 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "delivery-service built successfully" -ForegroundColor Green
} else {
    Write-Host "delivery-service build failed" -ForegroundColor Red
    cd ..
    exit 1
}
cd ..

Write-Host ""
Write-Host "Restarting services..." -ForegroundColor Yellow

# Stop services
docker-compose stop restaurant-service delivery-service 2>&1 | Out-Null

# Remove old containers
docker-compose rm -f restaurant-service delivery-service 2>&1 | Out-Null

# Start services with new code
docker-compose up -d restaurant-service delivery-service 2>&1 | Out-Null

Write-Host "Services restarted" -ForegroundColor Green
Write-Host ""

Write-Host "Waiting for services to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "Services should be ready now" -ForegroundColor Green
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host "  Rebuild Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "  1. Clear database: .\clear-data-simple.ps1" -ForegroundColor White
Write-Host "  2. Check http://localhost:3000/restaurants" -ForegroundColor White
Write-Host "  3. Should see 'No restaurants found'" -ForegroundColor White
Write-Host ""
