# Feature 4: Promotional Messages - Implementation Plan

## Current State Analysis

### ✅ Already Implemented:
1. Notification service with Kafka consumers
2. Order, payment, and delivery notifications
3. Basic notification message building

### ❌ Missing (To Implement):
1. Promotional campaign management
2. Customer segmentation
3. Message templates
4. Scheduled promotional messages
5. Campaign analytics
6. Multi-channel support (Email, SMS, Push)

## Implementation Strategy

### Phase 1: Campaign Management System
1. **Campaign Entity** - Store campaign details
2. **Campaign Repository** - CRUD operations
3. **Campaign Service** - Business logic
4. **Campaign Controller** - REST API endpoints

### Phase 2: Customer Segmentation
1. **Customer Segment Entity** - Define segments
2. **Segmentation Service** - Filter customers by criteria
3. **Segment Types**: All customers, by location, by order count, by total spent

### Phase 3: Message Templates
1. **Message Template Entity** - Reusable templates
2. **Template Service** - Template management
3. **Variable Substitution** - Personalization ({{name}}, {{discount}}, etc.)

### Phase 4: Campaign Execution
1. **Campaign Scheduler** - Schedule campaigns
2. **Campaign Executor** - Send messages to segments
3. **Batch Processing** - Handle large customer lists

### Phase 5: Analytics
1. **Campaign Analytics Entity** - Track performance
2. **Analytics Service** - Calculate metrics
3. **Reporting Endpoints** - View campaign results

## Database Schema

### campaigns Table
```sql
CREATE TABLE campaigns (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    message_template_id BIGINT,
    segment_type VARCHAR(50) NOT NULL,
    segment_criteria JSON,
    status VARCHAR(50) NOT NULL,
    scheduled_at TIMESTAMP,
    sent_at TIMESTAMP,
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### message_templates Table
```sql
CREATE TABLE message_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    subject VARCHAR(255),
    body TEXT NOT NULL,
    template_type VARCHAR(50) NOT NULL,
    variables JSON,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### campaign_analytics Table
```sql
CREATE TABLE campaign_analytics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    campaign_id BIGINT NOT NULL,
    total_recipients INT NOT NULL,
    sent_count INT DEFAULT 0,
    delivered_count INT DEFAULT 0,
    opened_count INT DEFAULT 0,
    clicked_count INT DEFAULT 0,
    conversion_count INT DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    FOREIGN KEY (campaign_id) REFERENCES campaigns(id)
);
```

## Files to Create

### Entities (3 files):
1. `Campaign.java` - Campaign details
2. `MessageTemplate.java` - Message templates
3. `CampaignAnalytics.java` - Campaign metrics

### DTOs (6 files):
1. `CreateCampaignRequest.java` - Create campaign
2. `CampaignResponse.java` - Campaign details
3. `CreateTemplateRequest.java` - Create template
4. `TemplateResponse.java` - Template details
5. `CampaignAnalyticsResponse.java` - Analytics data
6. `SegmentCriteria.java` - Segment filter criteria

### Enums (2 files):
1. `CampaignStatus.java` - DRAFT, SCHEDULED, SENDING, SENT, CANCELLED
2. `SegmentType.java` - ALL, BY_LOCATION, BY_ORDER_COUNT, BY_TOTAL_SPENT

### Repositories (3 files):
1. `CampaignRepository.java`
2. `MessageTemplateRepository.java`
3. `CampaignAnalyticsRepository.java`

### Services (4 files):
1. `CampaignService.java` - Campaign management
2. `MessageTemplateService.java` - Template management
3. `CustomerSegmentationService.java` - Customer filtering
4. `CampaignExecutorService.java` - Send campaigns

### Controllers (2 files):
1. `CampaignController.java` - Campaign CRUD
2. `MessageTemplateController.java` - Template CRUD

### Scheduler (1 file):
1. `CampaignScheduler.java` - Scheduled campaign execution

## API Endpoints to Add

### Campaign Management:
```
POST   /api/campaigns                    - Create campaign
GET    /api/campaigns                    - List all campaigns
GET    /api/campaigns/{id}               - Get campaign details
PUT    /api/campaigns/{id}               - Update campaign
DELETE /api/campaigns/{id}               - Delete campaign
POST   /api/campaigns/{id}/schedule      - Schedule campaign
POST   /api/campaigns/{id}/send          - Send campaign immediately
POST   /api/campaigns/{id}/cancel        - Cancel campaign
GET    /api/campaigns/{id}/analytics     - Get campaign analytics
```

### Message Templates:
```
POST   /api/templates                    - Create template
GET    /api/templates                    - List all templates
GET    /api/templates/{id}               - Get template details
PUT    /api/templates/{id}               - Update template
DELETE /api/templates/{id}               - Delete template
POST   /api/templates/{id}/preview       - Preview with sample data
```

### Customer Segments:
```
POST   /api/segments/preview             - Preview segment size
GET    /api/segments/types               - List segment types
```

## Segment Types

### 1. ALL_CUSTOMERS
- Send to all registered customers

### 2. BY_LOCATION
- Filter by delivery address city/state
- Criteria: `{"city": "New York"}`

### 3. BY_ORDER_COUNT
- Filter by number of orders placed
- Criteria: `{"minOrders": 5, "maxOrders": 100}`

### 4. BY_TOTAL_SPENT
- Filter by total amount spent
- Criteria: `{"minAmount": 100.00, "maxAmount": 1000.00}`

### 5. INACTIVE_CUSTOMERS
- Customers who haven't ordered in X days
- Criteria: `{"inactiveDays": 30}`

### 6. NEW_CUSTOMERS
- Customers registered in last X days
- Criteria: `{"registeredDays": 7}`

## Message Template Variables

Support for variable substitution:
- `{{customerName}}` - Customer's name
- `{{discountCode}}` - Promotional code
- `{{discountAmount}}` - Discount percentage/amount
- `{{expiryDate}}` - Offer expiry date
- `{{restaurantName}}` - Restaurant name
- `{{orderCount}}` - Customer's order count
- `{{totalSpent}}` - Customer's total spending

## Campaign Status Flow

```
DRAFT
  ↓ Schedule
SCHEDULED
  ↓ Execution time reached
SENDING
  ↓ All messages sent
SENT

CANCELLED (can happen from DRAFT or SCHEDULED)
```

## Implementation Order

1. ✅ Create enums (CampaignStatus, SegmentType)
2. ✅ Create entities (Campaign, MessageTemplate, CampaignAnalytics)
3. ✅ Create repositories
4. ✅ Create DTOs
5. ✅ Create MessageTemplateService and Controller
6. ✅ Create CustomerSegmentationService
7. ✅ Create CampaignService and Controller
8. ✅ Create CampaignExecutorService
9. ✅ Create CampaignScheduler
10. ✅ Update NotificationService for promotional messages
11. ✅ Add routes to API Gateway
12. ✅ Create test script

## Testing Strategy

### Test Script: `test-promotional-messages.ps1`
1. Login as admin
2. Create message templates
3. Preview templates with variables
4. Create campaigns for different segments
5. Preview segment sizes
6. Schedule campaign
7. Send campaign immediately
8. View campaign analytics
9. Cancel scheduled campaign

## Success Criteria

- ✅ Admins can create and manage campaigns
- ✅ Message templates with variable substitution
- ✅ Customer segmentation working
- ✅ Scheduled campaigns execute automatically
- ✅ Campaign analytics tracked
- ✅ Promotional messages sent to customers

## Dependencies

```xml
<!-- Already have Spring Boot, JPA, Kafka -->
<!-- May need scheduling support -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-scheduling</artifactId>
</dependency>
```

## Integration Points

### With User Service
- Fetch customer list for segmentation
- Get customer details (name, email, phone)

### With Order Service
- Get order count per customer
- Get total spent per customer
- Get last order date

### With Notification Service
- Send promotional messages
- Track delivery status
- Record analytics

## Next Steps After Feature 4

All SRS missing features will be complete:
1. ✅ Administrator Role & Functions
2. ✅ Restaurant Owner Management
3. ✅ Order Tracking for Customers
4. ✅ Promotional Messages

System will be feature-complete per SRS requirements!