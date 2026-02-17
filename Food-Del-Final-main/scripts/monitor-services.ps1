# Monitor Docker Compose Services
Write-Host "=== Food Delivery System - Service Monitor ===" -ForegroundColor Cyan
Write-Host ""

Write-Host "Checking Docker containers..." -ForegroundColor Yellow
docker ps -a --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

Write-Host ""
Write-Host "Checking service health..." -ForegroundColor Yellow
docker-compose ps

Write-Host ""
Write-Host "=== Quick Commands ===" -ForegroundColor Green
Write-Host "View all logs:          docker-compose logs"
Write-Host "View specific service:  docker-compose logs <service-name>"
Write-Host "Follow logs:            docker-compose logs -f"
Write-Host "Stop all services:      docker-compose down"
Write-Host "Restart services:       docker-compose restart"
Write-Host ""
Write-Host "=== Service URLs ===" -ForegroundColor Green
Write-Host "Eureka Dashboard:  http://localhost:8761"
Write-Host "API Gateway:       http://localhost:8080"
Write-Host "User Service:      http://localhost:8081"
Write-Host "Restaurant Service: http://localhost:8082"
Write-Host "Order Service:     http://localhost:8083"
Write-Host "Payment Service:   http://localhost:8084"
Write-Host "Delivery Service:  http://localhost:8085"
Write-Host "Notification Service: http://localhost:8086"
