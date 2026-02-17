# Reset Kafka Topics
Write-Host "Resetting Kafka topics..." -ForegroundColor Cyan

# Delete order-events topic
Write-Host "`nDeleting order-events topic..." -ForegroundColor Yellow
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --delete --topic order-events 2>$null

# Wait a bit
Start-Sleep -Seconds 3

# Recreate order-events topic
Write-Host "Recreating order-events topic..." -ForegroundColor Yellow
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --create --topic order-events --partitions 3 --replication-factor 1

Write-Host "`n✅ Topics reset! Old messages cleared." -ForegroundColor Green
Write-Host "Restarting delivery-service to reconnect..." -ForegroundColor Cyan

docker-compose restart delivery-service 2>&1 | Out-Null

Write-Host "Done! Ready to test." -ForegroundColor Green
