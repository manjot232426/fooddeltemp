# Fix Kafka and Restart Services

Write-Host "Stopping all services..." -ForegroundColor Yellow
docker-compose down

Write-Host "Starting infrastructure (MySQL, Zookeeper, Kafka)..." -ForegroundColor Yellow
docker-compose up -d mysqldb zookeeper kafka

Write-Host "Waiting for Kafka to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "Starting Eureka..." -ForegroundColor Yellow
docker-compose up -d eureka-server

Write-Host "Waiting for Eureka..." -ForegroundColor Yellow
Start-Sleep -Seconds 20

Write-Host "Starting all services..." -ForegroundColor Yellow
docker-compose up -d

Write-Host "Waiting for services to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "Done! All services should be running now." -ForegroundColor Green
Write-Host ""
Write-Host "Check status: docker-compose ps" -ForegroundColor Yellow
