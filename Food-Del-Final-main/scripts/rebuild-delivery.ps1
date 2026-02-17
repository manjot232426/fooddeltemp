# Rebuild Delivery Service

Write-Host "Building delivery-service..." -ForegroundColor Yellow
cd delivery-service
mvn clean package -DskipTests
cd ..

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build successful" -ForegroundColor Green
    Write-Host "Restarting service..." -ForegroundColor Yellow
    
    docker-compose stop delivery-service
    docker-compose rm -f delivery-service
    docker-compose up -d delivery-service
    
    Write-Host "Waiting for service to start..." -ForegroundColor Yellow
    Start-Sleep -Seconds 20
    
    Write-Host "Done! Delivery service updated." -ForegroundColor Green
    Write-Host ""
    Write-Host "Now test the flow:" -ForegroundColor Yellow
    Write-Host "1. Create an order as customer" -ForegroundColor White
    Write-Host "2. Confirm and mark as READY as owner" -ForegroundColor White
    Write-Host "3. Check agent queue - delivery should appear" -ForegroundColor White
} else {
    Write-Host "Build failed" -ForegroundColor Red
}
