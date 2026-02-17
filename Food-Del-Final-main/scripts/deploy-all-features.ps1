# Complete Deployment Script for All Features
# Deploys all 4 implemented features to the Food Delivery System

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Food Delivery System - Complete Deployment" -ForegroundColor Cyan
Write-Host "All 4 SRS Features Implementation" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Step 1: Check Docker
Write-Host "Step 1: Checking Docker Desktop..." -ForegroundColor Yellow
try {
    $dockerStatus = docker ps 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ Docker Desktop is not running!" -ForegroundColor Red
        Write-Host "Please start Docker Desktop and try again." -ForegroundColor Yellow
        exit 1
    }
    Write-Host "✅ Docker Desktop is running" -ForegroundColor Green
} catch {
    Write-Host "❌ Docker is not installed or not accessible" -ForegroundColor Red
    exit 1
}

# Step 2: Stop existing services
Write-Host "`nStep 2: Stopping existing services..." -ForegroundColor Yellow
docker-compose down
Write-Host "✅ Services stopped" -ForegroundColor Green

# Step 3: Build modified services
Write-Host "`nStep 3: Building modified services..." -ForegroundColor Yellow
Write-Host "This may take 5-10 minutes..." -ForegroundColor Gray

$services = @(
    "user-service",
    "restaurant-service", 
    "order-service",
    "notification-service",
    "api-gateway"
)

foreach ($service in $services) {
    Write-Host "  Building $service..." -ForegroundColor Cyan
    docker-compose build $service
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ Failed to build $service" -ForegroundColor Red
        exit 1
    }
}

Write-Host "✅ All services built successfully" -ForegroundColor Green

# Step 4: Start all services
Write-Host "`nStep 4: Starting all services..." -ForegroundColor Yellow
docker-compose up -d

Write-Host "✅ Services started" -ForegroundColor Green

# Step 5: Wait for services to be healthy
Write-Host "`nStep 5: Waiting for services to be healthy..." -ForegroundColor Yellow
Write-Host "This may take 30-60 seconds..." -ForegroundColor Gray

$maxWaitTime = 120
$waitInterval = 5
$elapsedTime = 0

while ($elapsedTime -lt $maxWaitTime) {
    Start-Sleep -Seconds $waitInterval
    $elapsedTime += $waitInterval
    
    $status = docker-compose ps
    Write-Host "  Waiting... ($elapsedTime seconds)" -ForegroundColor Gray
    
    # Check if all services are up
    $allUp = $true
    foreach ($service in $services) {
        if ($status -notmatch "$service.*Up") {
            $allUp = $false
            break
        }
    }
    
    if ($allUp) {
        Write-Host "✅ All services are healthy" -ForegroundColor Green
        break
    }
}

if ($elapsedTime -ge $maxWaitTime) {
    Write-Host "⚠️  Services took longer than expected to start" -ForegroundColor Yellow
    Write-Host "Check service status with: docker-compose ps" -ForegroundColor Gray
}

# Step 6: Display service status
Write-Host "`nStep 6: Service Status" -ForegroundColor Yellow
docker-compose ps

# Step 7: Display service URLs
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Deployment Complete!" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "Service URLs:" -ForegroundColor White
Write-Host "  API Gateway:          http://localhost:8080" -ForegroundColor Gray
Write-Host "  Eureka Server:        http://localhost:8761" -ForegroundColor Gray
Write-Host "  User Service:         http://localhost:8081" -ForegroundColor Gray
Write-Host "  Restaurant Service:   http://localhost:8082" -ForegroundColor Gray
Write-Host "  Order Service:        http://localhost:8083" -ForegroundColor Gray
Write-Host "  Payment Service:      http://localhost:8084" -ForegroundColor Gray
Write-Host "  Delivery Service:     http://localhost:8085" -ForegroundColor Gray
Write-Host "  Notification Service: http://localhost:8086" -ForegroundColor Gray

Write-Host "`nWebSocket Endpoint:" -ForegroundColor White
Write-Host "  Order Tracking:       ws://localhost:8083/ws/order-tracking" -ForegroundColor Gray

Write-Host "`nDefault Admin Credentials:" -ForegroundColor White
Write-Host "  Email:    admin@fooddel.com" -ForegroundColor Gray
Write-Host "  Password: admin123" -ForegroundColor Gray

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Implemented Features (4/4 - 100%)" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "✅ Feature 1: Administrator Role & Functions" -ForegroundColor Green
Write-Host "   - User management" -ForegroundColor Gray
Write-Host "   - Role management" -ForegroundColor Gray
Write-Host "   - System statistics" -ForegroundColor Gray
Write-Host "   - Service health monitoring" -ForegroundColor Gray

Write-Host "`n✅ Feature 2: Restaurant Owner Management" -ForegroundColor Green
Write-Host "   - Ownership verification" -ForegroundColor Gray
Write-Host "   - Owner dashboard" -ForegroundColor Gray
Write-Host "   - Restaurant statistics" -ForegroundColor Gray
Write-Host "   - Menu management" -ForegroundColor Gray

Write-Host "`n✅ Feature 3: Order Tracking for Customers" -ForegroundColor Green
Write-Host "   - Real-time order tracking" -ForegroundColor Gray
Write-Host "   - WebSocket live updates" -ForegroundColor Gray
Write-Host "   - Order timeline/history" -ForegroundColor Gray
Write-Host "   - Progress percentage" -ForegroundColor Gray

Write-Host "`n✅ Feature 4: Promotional Messages" -ForegroundColor Green
Write-Host "   - Campaign management" -ForegroundColor Gray
Write-Host "   - Message templates" -ForegroundColor Gray
Write-Host "   - Customer segmentation" -ForegroundColor Gray
Write-Host "   - Campaign analytics" -ForegroundColor Gray

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Testing" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "Run individual feature tests:" -ForegroundColor White
Write-Host "  .\test-admin-features.ps1" -ForegroundColor Cyan
Write-Host "  .\test-owner-features.ps1" -ForegroundColor Cyan
Write-Host "  .\test-order-tracking.ps1" -ForegroundColor Cyan
Write-Host "  .\test-promotional-messages.ps1" -ForegroundColor Cyan

Write-Host "`nRun complete flow test:" -ForegroundColor White
Write-Host "  .\test-complete-flow.ps1" -ForegroundColor Cyan

Write-Host "`nMonitor services:" -ForegroundColor White
Write-Host "  .\monitor-services.ps1" -ForegroundColor Cyan

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Useful Commands" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "View logs:" -ForegroundColor White
Write-Host "  docker-compose logs -f [service-name]" -ForegroundColor Gray

Write-Host "`nRestart a service:" -ForegroundColor White
Write-Host "  docker-compose restart [service-name]" -ForegroundColor Gray

Write-Host "`nStop all services:" -ForegroundColor White
Write-Host "  docker-compose down" -ForegroundColor Gray

Write-Host "`nClean restart (removes volumes):" -ForegroundColor White
Write-Host "  docker-compose down -v" -ForegroundColor Gray
Write-Host "  docker-compose up -d" -ForegroundColor Gray

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Documentation" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "Feature Documentation:" -ForegroundColor White
Write-Host "  FEATURE_1_COMPLETE.md - Admin features" -ForegroundColor Gray
Write-Host "  FEATURE_2_COMPLETE.md - Owner management" -ForegroundColor Gray
Write-Host "  FEATURE_3_COMPLETE.md - Order tracking" -ForegroundColor Gray
Write-Host "  FEATURE_4_COMPLETE.md - Promotional messages" -ForegroundColor Gray

Write-Host "`nDeployment Guides:" -ForegroundColor White
Write-Host "  FEATURE_1_DEPLOYMENT.md" -ForegroundColor Gray
Write-Host "  FEATURE_2_DEPLOYMENT.md" -ForegroundColor Gray
Write-Host "  FEATURE_3_DEPLOYMENT.md" -ForegroundColor Gray
Write-Host "  FEATURE_4_DEPLOYMENT.md" -ForegroundColor Gray

Write-Host "`nOverall Status:" -ForegroundColor White
Write-Host "  FEATURES_IMPLEMENTATION_STATUS.md" -ForegroundColor Gray
Write-Host "  ALL_FEATURES_COMPLETE.md" -ForegroundColor Gray

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "🎉 Deployment Complete! 🎉" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "All 4 SRS features are now deployed and ready for testing!" -ForegroundColor Green
Write-Host "Happy testing! 🚀" -ForegroundColor Cyan
