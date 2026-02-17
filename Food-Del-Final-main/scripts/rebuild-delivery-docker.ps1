# Rebuild Delivery Service using Docker

Write-Host "Building delivery-service using Docker..." -ForegroundColor Yellow

# Build using Docker Maven image
docker run --rm -v "${PWD}/delivery-service:/app" -w /app maven:3.9-eclipse-temurin-17 mvn clean package -DskipTests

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
    Write-Host "Now test:" -ForegroundColor Yellow
    Write-Host "1. Mark an order as READY (owner page)" -ForegroundColor White
    Write-Host "2. Check agent queue - delivery should appear!" -ForegroundColor White
    Write-Host ""
    Write-Host "Check logs: docker-compose logs delivery-service | Select-String 'READY'" -ForegroundColor Cyan
} else {
    Write-Host "Build failed" -ForegroundColor Red
}
