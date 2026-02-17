# Rebuild Restaurant Service Only

Write-Host "Building restaurant-service..." -ForegroundColor Yellow
cd restaurant-service
mvn clean package -DskipTests
cd ..

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build successful" -ForegroundColor Green
    Write-Host "Restarting service..." -ForegroundColor Yellow
    
    docker-compose stop restaurant-service
    docker-compose rm -f restaurant-service
    docker-compose up -d restaurant-service
    
    Write-Host "Waiting for service to start..." -ForegroundColor Yellow
    Start-Sleep -Seconds 20
    
    Write-Host "Done! Try creating a restaurant now." -ForegroundColor Green
} else {
    Write-Host "Build failed" -ForegroundColor Red
}
