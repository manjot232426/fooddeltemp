# Rebuild Order Service using Docker

Write-Host "Building order-service using Docker..." -ForegroundColor Yellow

# Build using Docker Maven image
docker run --rm -v "${PWD}/order-service:/app" -w /app maven:3.9-eclipse-temurin-17 mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build successful" -ForegroundColor Green
    Write-Host "Restarting service..." -ForegroundColor Yellow
    
    docker-compose stop order-service
    docker-compose rm -f order-service
    docker-compose up -d order-service
    
    Write-Host "Waiting for service to start..." -ForegroundColor Yellow
    Start-Sleep -Seconds 20
    
    Write-Host "Done! Order service updated." -ForegroundColor Green
    Write-Host ""
    Write-Host "Refresh the owner orders page - status dropdown should now work!" -ForegroundColor Yellow
} else {
    Write-Host "Build failed" -ForegroundColor Red
}
