# Clear Database - Simple Version
docker-compose up -d mysqldb
Start-Sleep -Seconds 15
Get-Content clear-all-data.sql | docker exec -i mysqldb mysql -uroot -proot
Write-Host "Done"
