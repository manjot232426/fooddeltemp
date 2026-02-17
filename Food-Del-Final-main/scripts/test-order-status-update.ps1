# Test Order Status Update
Write-Host "Testing Order Status Update..." -ForegroundColor Cyan

# Get auth token for owner
$loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
    -Method POST `
    -ContentType "application/json" `
    -Body '{"email":"owner@fooddel.com","password":"password"}'

$token = $loginResponse.token
Write-Host "Logged in as owner" -ForegroundColor Green

# Update order 1 to READY status
Write-Host "`nUpdating order 1 to READY status..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/orders/1/status" `
        -Method PUT `
        -Headers @{
            "Authorization" = "Bearer $token"
            "Content-Type" = "application/json"
        } `
        -Body '{"status":"READY"}'
    
    Write-Host "Success! Order updated:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
    Write-Host $_.Exception.Response.StatusCode -ForegroundColor Red
}

Write-Host "`nCheck order-service logs for event publishing:" -ForegroundColor Cyan
Write-Host "docker logs order-service --tail 20" -ForegroundColor White
