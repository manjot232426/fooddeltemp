# Rebuild Delivery Service - Simple Method

Write-Host "Rebuilding delivery-service..." -ForegroundColor Yellow

docker-compose build delivery-service

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build successful" -ForegroundColor Green
    Write-Host "Restarting service..." -ForegroundColor Yellow
    
    docker-compose up -d delivery-service
    
    Write-Host "Waiting for service to start..." -ForegroundColor Yellow
    Start-Sleep -Seconds 20
    
    Write-Host "Done! Delivery service updated." -ForegroundColor Green
    Write-Host ""
    Write-Host "Test: Mark order as READY, then check agent queue" -ForegroundColor Yellow
} else {
    Write-Host "Build failed" -ForegroundColor Red
}
