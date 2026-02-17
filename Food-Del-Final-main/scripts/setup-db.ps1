# Setup Owner Data - Simple Version
docker-compose up -d mysqldb
Start-Sleep -Seconds 15
Get-Content setup-owner-data.sql | docker exec -i mysqldb mysql -uroot -proot
Write-Host "Done - Restaurant created"
