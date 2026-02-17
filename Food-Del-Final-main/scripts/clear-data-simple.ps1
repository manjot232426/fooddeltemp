# Simple Clear Data Script
# Run this if the main script has issues

Write-Host "Starting MySQL container..." -ForegroundColor Yellow
docker-compose up -d mysqldb

Write-Host "Waiting for MySQL to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

Write-Host "Clearing data..." -ForegroundColor Yellow
Get-Content clear-all-data.sql | docker exec -i mysqldb mysql -uroot -proot

if ($LASTEXITCODE -eq 0) {
    Write-Host "Data cleared successfully!" -ForegroundColor Green
} else {
    Write-Host "Failed to clear data" -ForegroundColor Red
}
