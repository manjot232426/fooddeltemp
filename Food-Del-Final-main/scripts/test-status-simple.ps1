# Simple test - update order status directly
Write-Host "Updating order 3 from PREPARING to READY..." -ForegroundColor Cyan

$body = @{
    status = "READY"
} | ConvertTo-Json

Write-Host "Request body: $body" -ForegroundColor Yellow

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8083/orders/3/status" `
        -Method PUT `
        -ContentType "application/json" `
        -Body $body `
        -UseBasicParsing
    
    Write-Host "`nSuccess! Status Code: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "`nError: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Yellow
    }
}

Write-Host "`nChecking order-service logs..." -ForegroundColor Cyan
Start-Sleep -Seconds 2
docker logs order-service --tail 30 | Select-String -Pattern "Updating order|Publishing|event" -Context 0,2
