# Simple Setup Owner Data Script

Write-Host "Setting up owner restaurant data..." -ForegroundColor Cyan

# Start MySQL if not running
docker-compose up -d mysqldb
Start-Sleep -Seconds 15

# Run the SQL script
Get-Content setup-owner-data.sql | docker exec -i mysqldb mysql -uroot -proot

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "Setup completed successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Restaurant 'Bella Italia' created with 12 menu items" -ForegroundColor White
    Write-Host ""
    Write-Host "Login as: owner@fooddel.com / password" -ForegroundColor Yellow
    Write-Host ""
} else {
    Write-Host "Setup failed!" -ForegroundColor Red
}
