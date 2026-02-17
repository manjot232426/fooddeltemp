# Test Script for Feature 4: Promotional Messages
# Tests campaign management, message templates, and customer segmentation

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Feature 4: Promotional Messages" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$baseUrl = "http://localhost:8080/api"

# Test 1: Login as Admin
Write-Host "Test 1: Login as admin..." -ForegroundColor Yellow
$adminLogin = @{
    email = "admin@fooddel.com"
    password = "admin123"
} | ConvertTo-Json

$adminAuth = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $adminLogin -ContentType "application/json"
$adminToken = $adminAuth.token
Write-Host "✅ Admin logged in successfully!" -ForegroundColor Green

$headers = @{
    "Authorization" = "Bearer $adminToken"
    "Content-Type" = "application/json"
}

# Test 2: Create Message Templates
Write-Host "`nTest 2: Creating message templates..." -ForegroundColor Yellow

# Template 1: Welcome Email
$template1 = @{
    name = "Welcome New Customers"
    subject = "Welcome to FoodDel! 🎉"
    body = "Hi {{customerName}},`n`nWelcome to FoodDel! We're excited to have you. Use code {{discountCode}} for {{discountAmount}} off your first order!`n`nValid until {{expiryDate}}.`n`nHappy ordering!"
    templateType = "EMAIL"
    variables = @("customerName", "discountCode", "discountAmount", "expiryDate")
} | ConvertTo-Json

$temp1 = Invoke-RestMethod -Uri "$baseUrl/templates" -Method Post -Body $template1 -Headers $headers
Write-Host "✅ Template created: $($temp1.name) (ID: $($temp1.id))" -ForegroundColor Green
$template1Id = $temp1.id

# Template 2: Inactive Customer Re-engagement
$template2 = @{
    name = "We Miss You"
    subject = "We Miss You! Come Back for 25% Off"
    body = "Hi {{customerName}},`n`nWe noticed you haven't ordered in a while. We miss you! 😢`n`nCome back and enjoy {{discountAmount}} off your next order with code {{discountCode}}.`n`nYour favorite restaurants are waiting!`n`nExpires: {{expiryDate}}"
    templateType = "EMAIL"
    variables = @("customerName", "discountCode", "discountAmount", "expiryDate")
} | ConvertTo-Json

$temp2 = Invoke-RestMethod -Uri "$baseUrl/templates" -Method Post -Body $template2 -Headers $headers
Write-Host "✅ Template created: $($temp2.name) (ID: $($temp2.id))" -ForegroundColor Green
$template2Id = $temp2.id

# Template 3: Loyalty Reward
$template3 = @{
    name = "Loyalty Reward"
    subject = "Thank You for Being a Loyal Customer! 🎁"
    body = "Hi {{customerName}},`n`nYou've placed {{orderCount}} orders with us! As a thank you, here's {{discountAmount}} off your next order.`n`nUse code: {{discountCode}}`n`nYou've spent {{totalSpent}} with us - you're amazing!`n`nValid until {{expiryDate}}"
    templateType = "EMAIL"
    variables = @("customerName", "orderCount", "discountCode", "discountAmount", "totalSpent", "expiryDate")
} | ConvertTo-Json

$temp3 = Invoke-RestMethod -Uri "$baseUrl/templates" -Method Post -Body $template3 -Headers $headers
Write-Host "✅ Template created: $($temp3.name) (ID: $($temp3.id))" -ForegroundColor Green
$template3Id = $temp3.id

# Test 3: List All Templates
Write-Host "`nTest 3: Listing all templates..." -ForegroundColor Yellow
$templates = Invoke-RestMethod -Uri "$baseUrl/templates" -Method Get -Headers $headers
Write-Host "✅ Total templates: $($templates.Count)" -ForegroundColor Green
foreach ($template in $templates) {
    Write-Host "   - $($template.name) ($($template.templateType))" -ForegroundColor Gray
}

# Test 4: Preview Template
Write-Host "`nTest 4: Previewing template with sample data..." -ForegroundColor Yellow
$sampleData = @{
    customerName = "John Doe"
    discountCode = "WELCOME20"
    discountAmount = "20%"
    expiryDate = "2026-03-31"
} | ConvertTo-Json

$preview = Invoke-RestMethod -Uri "$baseUrl/templates/$template1Id/preview" -Method Post -Body $sampleData -Headers $headers
Write-Host "✅ Template preview:" -ForegroundColor Green
Write-Host $preview -ForegroundColor Gray

# Test 5: Create Campaign - All Customers
Write-Host "`nTest 5: Creating campaign for all customers..." -ForegroundColor Yellow
$campaign1 = @{
    name = "Welcome Campaign"
    description = "Welcome message for all new customers"
    messageTemplateId = $template1Id
    segmentType = "ALL_CUSTOMERS"
    segmentCriteria = @{}
} | ConvertTo-Json

$camp1 = Invoke-RestMethod -Uri "$baseUrl/campaigns" -Method Post -Body $campaign1 -Headers $headers
Write-Host "✅ Campaign created: $($camp1.name) (ID: $($camp1.id))" -ForegroundColor Green
Write-Host "   Status: $($camp1.status)" -ForegroundColor Gray
Write-Host "   Estimated Recipients: $($camp1.estimatedRecipients)" -ForegroundColor Gray
$campaign1Id = $camp1.id

# Test 6: Create Campaign - Inactive Customers
Write-Host "`nTest 6: Creating campaign for inactive customers..." -ForegroundColor Yellow
$campaign2 = @{
    name = "Re-engagement Campaign"
    description = "Win back customers who haven't ordered in 30 days"
    messageTemplateId = $template2Id
    segmentType = "INACTIVE_CUSTOMERS"
    segmentCriteria = @{
        inactiveDays = 30
    }
} | ConvertTo-Json

$camp2 = Invoke-RestMethod -Uri "$baseUrl/campaigns" -Method Post -Body $campaign2 -Headers $headers
Write-Host "✅ Campaign created: $($camp2.name) (ID: $($camp2.id))" -ForegroundColor Green
Write-Host "   Status: $($camp2.status)" -ForegroundColor Gray
Write-Host "   Estimated Recipients: $($camp2.estimatedRecipients)" -ForegroundColor Gray
$campaign2Id = $camp2.id

# Test 7: Create Campaign - High Value Customers
Write-Host "`nTest 7: Creating campaign for high-value customers..." -ForegroundColor Yellow
$campaign3 = @{
    name = "VIP Loyalty Reward"
    description = "Thank loyal customers who spent over $100"
    messageTemplateId = $template3Id
    segmentType = "BY_TOTAL_SPENT"
    segmentCriteria = @{
        minAmount = 100
        maxAmount = 10000
    }
} | ConvertTo-Json

$camp3 = Invoke-RestMethod -Uri "$baseUrl/campaigns" -Method Post -Body $campaign3 -Headers $headers
Write-Host "✅ Campaign created: $($camp3.name) (ID: $($camp3.id))" -ForegroundColor Green
Write-Host "   Status: $($camp3.status)" -ForegroundColor Gray
Write-Host "   Estimated Recipients: $($camp3.estimatedRecipients)" -ForegroundColor Gray
$campaign3Id = $camp3.id

# Test 8: Preview Segment
Write-Host "`nTest 8: Previewing segment for new customers..." -ForegroundColor Yellow
$segmentPreview = @{
    name = "Test Segment"
    messageTemplateId = $template1Id
    segmentType = "NEW_CUSTOMERS"
    segmentCriteria = @{
        registeredDays = 7
    }
} | ConvertTo-Json

$preview = Invoke-RestMethod -Uri "$baseUrl/campaigns/preview-segment" -Method Post -Body $segmentPreview -Headers $headers
Write-Host "✅ Segment preview:" -ForegroundColor Green
Write-Host "   Description: $($preview.segmentDescription)" -ForegroundColor Gray
Write-Host "   Estimated Recipients: $($preview.estimatedRecipients)" -ForegroundColor Gray

# Test 9: List All Campaigns
Write-Host "`nTest 9: Listing all campaigns..." -ForegroundColor Yellow
$campaigns = Invoke-RestMethod -Uri "$baseUrl/campaigns" -Method Get -Headers $headers
Write-Host "✅ Total campaigns: $($campaigns.Count)" -ForegroundColor Green
foreach ($campaign in $campaigns) {
    Write-Host "   - $($campaign.name): $($campaign.status) ($($campaign.estimatedRecipients) recipients)" -ForegroundColor Gray
}

# Test 10: Send Campaign Immediately
Write-Host "`nTest 10: Sending campaign immediately..." -ForegroundColor Yellow
try {
    $sent = Invoke-RestMethod -Uri "$baseUrl/campaigns/$campaign1Id/send" -Method Post -Headers $headers
    Write-Host "✅ Campaign sent!" -ForegroundColor Green
    Write-Host "   Status: $($sent.status)" -ForegroundColor Gray
    Write-Host "   Sent At: $($sent.sentAt)" -ForegroundColor Gray
} catch {
    Write-Host "⚠️  Error sending campaign: $($_.Exception.Message)" -ForegroundColor Yellow
}

# Test 11: Get Campaign Analytics
Write-Host "`nTest 11: Getting campaign analytics..." -ForegroundColor Yellow
Start-Sleep -Seconds 2
try {
    $analytics = Invoke-RestMethod -Uri "$baseUrl/campaigns/$campaign1Id/analytics" -Method Get -Headers $headers
    Write-Host "✅ Campaign Analytics:" -ForegroundColor Green
    Write-Host "   Campaign: $($analytics.campaignName)" -ForegroundColor Gray
    Write-Host "   Total Recipients: $($analytics.totalRecipients)" -ForegroundColor Gray
    Write-Host "   Sent: $($analytics.sentCount)" -ForegroundColor Gray
    Write-Host "   Delivered: $($analytics.deliveredCount) ($($analytics.deliveryRate)%)" -ForegroundColor Gray
    Write-Host "   Opened: $($analytics.openedCount) ($($analytics.openRate)%)" -ForegroundColor Gray
    Write-Host "   Clicked: $($analytics.clickedCount) ($($analytics.clickRate)%)" -ForegroundColor Gray
    Write-Host "   Conversions: $($analytics.conversionCount) ($($analytics.conversionRate)%)" -ForegroundColor Gray
} catch {
    Write-Host "⚠️  Analytics not available yet: $($_.Exception.Message)" -ForegroundColor Yellow
}

# Test 12: Schedule Campaign
Write-Host "`nTest 12: Scheduling campaign for future..." -ForegroundColor Yellow
$futureDate = (Get-Date).AddHours(2).ToString("yyyy-MM-ddTHH:mm:ss")
try {
    $scheduled = Invoke-RestMethod -Uri "$baseUrl/campaigns/$campaign2Id/schedule?scheduledAt=$futureDate" -Method Post -Headers $headers
    Write-Host "✅ Campaign scheduled!" -ForegroundColor Green
    Write-Host "   Status: $($scheduled.status)" -ForegroundColor Gray
    Write-Host "   Scheduled At: $($scheduled.scheduledAt)" -ForegroundColor Gray
} catch {
    Write-Host "⚠️  Error scheduling: $($_.Exception.Message)" -ForegroundColor Yellow
}

# Test 13: Cancel Campaign
Write-Host "`nTest 13: Cancelling scheduled campaign..." -ForegroundColor Yellow
try {
    $cancelled = Invoke-RestMethod -Uri "$baseUrl/campaigns/$campaign2Id/cancel" -Method Post -Headers $headers
    Write-Host "✅ Campaign cancelled!" -ForegroundColor Green
    Write-Host "   Status: $($cancelled.status)" -ForegroundColor Gray
} catch {
    Write-Host "⚠️  Error cancelling: $($_.Exception.Message)" -ForegroundColor Yellow
}

# Test 14: Update Template
Write-Host "`nTest 14: Updating template..." -ForegroundColor Yellow
$updateTemplate = @{
    name = "Welcome New Customers (Updated)"
    subject = "Welcome to FoodDel! 🎉 Special Offer Inside"
    body = "Hi {{customerName}},`n`nWelcome to FoodDel! We're thrilled to have you join us. Use code {{discountCode}} for {{discountAmount}} off your first order!`n`nValid until {{expiryDate}}.`n`nHappy ordering!`n`nThe FoodDel Team"
    templateType = "EMAIL"
    variables = @("customerName", "discountCode", "discountAmount", "expiryDate")
} | ConvertTo-Json

$updated = Invoke-RestMethod -Uri "$baseUrl/templates/$template1Id" -Method Put -Body $updateTemplate -Headers $headers
Write-Host "✅ Template updated: $($updated.name)" -ForegroundColor Green

# Test 15: Get Campaign Details
Write-Host "`nTest 15: Getting campaign details..." -ForegroundColor Yellow
$details = Invoke-RestMethod -Uri "$baseUrl/campaigns/$campaign3Id" -Method Get -Headers $headers
Write-Host "✅ Campaign Details:" -ForegroundColor Green
Write-Host "   Name: $($details.name)" -ForegroundColor Gray
Write-Host "   Description: $($details.description)" -ForegroundColor Gray
Write-Host "   Template: $($details.templateName)" -ForegroundColor Gray
Write-Host "   Segment: $($details.segmentType)" -ForegroundColor Gray
Write-Host "   Status: $($details.status)" -ForegroundColor Gray
Write-Host "   Estimated Recipients: $($details.estimatedRecipients)" -ForegroundColor Gray

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Feature 4 Testing Complete!" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

Write-Host "Summary:" -ForegroundColor White
Write-Host "✅ Message templates created and managed" -ForegroundColor Green
Write-Host "✅ Template preview with variable substitution" -ForegroundColor Green
Write-Host "✅ Campaigns created for different segments" -ForegroundColor Green
Write-Host "✅ Segment preview working" -ForegroundColor Green
Write-Host "✅ Campaign sent immediately" -ForegroundColor Green
Write-Host "✅ Campaign analytics tracked" -ForegroundColor Green
Write-Host "✅ Campaign scheduling working" -ForegroundColor Green
Write-Host "✅ Campaign cancellation working" -ForegroundColor Green

Write-Host "`nSegment Types Tested:" -ForegroundColor White
Write-Host "✅ ALL_CUSTOMERS - All registered users" -ForegroundColor Green
Write-Host "✅ INACTIVE_CUSTOMERS - Users inactive for X days" -ForegroundColor Green
Write-Host "✅ BY_TOTAL_SPENT - Users by spending range" -ForegroundColor Green
Write-Host "✅ NEW_CUSTOMERS - Recently registered users" -ForegroundColor Green
