# Complete Backend API Endpoints Reference

## Base URL
```
http://localhost:8080/api
```

All endpoints require JWT token in Authorization header (except auth endpoints):
```
Authorization: Bearer <jwt-token>
```

---

## 1. AUTHENTICATION ENDPOINTS

### 1.1 Register User
```http
POST /api/auth/register
Content-Type: application/json

Request Body:
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "role": "CUSTOMER"  // CUSTOMER, OWNER, AGENT, ADMIN
}

Response: 200 OK
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "CUSTOMER",
  "createdAt": "2024-01-15T10:30:00"
}
```

### 1.2 Login
```http
POST /api/auth/login
Content-Type: application/json

Request Body:
{
  "email": "customer@fooddel.com",
  "password": "customer123"
}

Response: 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "name": "Customer User",
  "email": "customer@fooddel.com",
  "role": "CUSTOMER"
}
```

### 1.3 Get Current User
```http
GET /api/users/me
Authorization: Bearer <token>

Response: 200 OK
{
  "principal": "customer@fooddel.com",
  "authorities": ["ROLE_CUSTOMER"]
}
```

---

## 2. RESTAURANT ENDPOINTS

### 2.1 Get All Restaurants
```http
GET /api/restaurants
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "id": 1,
    "name": "Pizza Palace",
    "description": "Authentic Italian pizzas",
    "address": "123 Main St",
    "phone": "+1234567890",
    "ownerId": 2,
    "active": true,
    "cuisineType": "Italian",
    "rating": 4.5,
    "deliveryTime": 30,
    "deliveryFee": 2.99,
    "status": "OPEN",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
]
```

### 2.2 Get Restaurant by ID
```http
GET /api/restaurants/{id}
Authorization: Bearer <token>

Response: 200 OK
{
  "id": 1,
  "name": "Pizza Palace",
  ...
}
```

### 2.3 Create Restaurant (OWNER only)
```http
POST /api/restaurants
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "New Restaurant",
  "description": "Great food",
  "address": "456 Oak St",
  "phone": "+1987654321"
}

Response: 201 Created
{
  "id": 6,
  "name": "New Restaurant",
  ...
}
```

### 2.4 Update Restaurant (OWNER only)
```http
PUT /api/restaurants/{id}
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "Updated Name",
  "description": "Updated description",
  "address": "New address",
  "phone": "+1111111111"
}

Response: 200 OK
```

### 2.5 Delete Restaurant (OWNER only)
```http
DELETE /api/restaurants/{id}
Authorization: Bearer <token>

Response: 200 OK
{
  "message": "Restaurant deleted successfully"
}
```

### 2.6 Update Restaurant Status (OWNER only)
```http
PATCH /api/restaurants/{id}/status
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "active": false
}

Response: 200 OK
```

### 2.7 Get Restaurants by Owner
```http
GET /api/restaurants/owner/{ownerId}
Authorization: Bearer <token>

Response: 200 OK
[...]
```

---

## 3. MENU ENDPOINTS

### 3.1 Get Menu Items by Restaurant
```http
GET /api/restaurants/{restaurantId}/menu
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "id": 1,
    "name": "Margherita Pizza",
    "description": "Classic pizza with tomato and mozzarella",
    "price": 12.99,
    "category": "Pizza",
    "available": true,
    "imageUrl": null,
    "restaurantId": 1,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
]
```

### 3.2 Get Menu Item by ID
```http
GET /api/menu/{menuId}
Authorization: Bearer <token>

Response: 200 OK
{
  "id": 1,
  "name": "Margherita Pizza",
  ...
}
```

### 3.3 Add Menu Item (OWNER only)
```http
POST /api/restaurants/{restaurantId}/menu
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "Pepperoni Pizza",
  "description": "Pizza with pepperoni",
  "price": 14.99,
  "category": "Pizza",
  "available": true
}

Response: 201 Created
```

### 3.4 Update Menu Item (OWNER only)
```http
PUT /api/menu/{menuId}
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "Updated Pizza",
  "description": "Updated description",
  "price": 15.99,
  "category": "Pizza",
  "available": true
}

Response: 200 OK
```

### 3.5 Delete Menu Item (OWNER only)
```http
DELETE /api/menu/{menuId}
Authorization: Bearer <token>

Response: 200 OK
{
  "message": "Menu item deleted successfully"
}
```

### 3.6 Update Menu Item Status (OWNER only)
```http
PATCH /api/menu/{menuId}/status
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "available": false
}

Response: 200 OK
```

---

## 4. ORDER ENDPOINTS

### 4.1 Create Order (CUSTOMER only)
```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "customerId": 1,
  "restaurantId": 1,
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "price": 12.99
    }
  ],
  "deliveryAddress": "123 Customer St",
  "paymentMethod": "CARD",
  "totalAmount": 28.97
}

Response: 201 Created
{
  "id": 1,
  "customerId": 1,
  "restaurantId": 1,
  "status": "PENDING",
  "items": [...],
  "deliveryAddress": "123 Customer St",
  "totalAmount": 28.97,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### 4.2 Get Order by ID
```http
GET /api/orders/{id}
Authorization: Bearer <token>

Response: 200 OK
```

### 4.3 Get Orders by Customer
```http
GET /api/orders/customer/{customerId}
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 4.4 Get Orders by Restaurant (OWNER only)
```http
GET /api/orders/restaurant/{restaurantId}
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 4.5 Get All Orders (ADMIN only)
```http
GET /api/orders
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 4.6 Update Order Status
```http
PUT /api/orders/{id}/status
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "status": "CONFIRMED"  // PENDING, CONFIRMED, PREPARING, READY, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
}

Response: 200 OK
```

### 4.7 Cancel Order
```http
DELETE /api/orders/{id}
Authorization: Bearer <token>

Response: 204 No Content
```

---

## 5. ORDER TRACKING ENDPOINTS

### 5.1 Track Order
```http
GET /api/tracking/order/{orderId}
Authorization: Bearer <token>

Response: 200 OK
{
  "orderId": 1,
  "status": "OUT_FOR_DELIVERY",
  "estimatedDeliveryTime": "30 mins",
  "agentName": "John Agent",
  "agentPhone": "+1234567890",
  "currentLocation": {
    "lat": 40.7128,
    "lng": -74.0060
  },
  "timeline": [
    "Order Placed",
    "Restaurant Confirmed",
    "Preparing Food",
    "Out for Delivery"
  ]
}
```

### 5.2 Get Active Orders for Customer
```http
GET /api/tracking/customer/{customerId}/active
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 5.3 Get Order Timeline
```http
GET /api/tracking/order/{orderId}/timeline
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "status": "PENDING",
    "timestamp": "2024-01-15T10:30:00",
    "message": "Order placed"
  },
  {
    "status": "CONFIRMED",
    "timestamp": "2024-01-15T10:32:00",
    "message": "Restaurant confirmed order"
  }
]
```

---

## 6. OWNER DASHBOARD ENDPOINTS

### 6.1 Get Owner Restaurants
```http
GET /api/owner/restaurants
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 6.2 Get Restaurant Stats
```http
GET /api/owner/restaurants/{id}/stats
Authorization: Bearer <token>

Response: 200 OK
{
  "totalOrders": 150,
  "todayOrders": 12,
  "totalRevenue": 4500.50,
  "todayRevenue": 350.00,
  "avgRating": 4.5,
  "pendingOrders": 3
}
```

### 6.3 Get Owner Dashboard
```http
GET /api/owner/dashboard
Authorization: Bearer <token>

Response: 200 OK
{
  "todayOrders": 12,
  "todayRevenue": 350.00,
  "pendingOrders": 3,
  "avgRating": 4.5,
  "recentOrders": [...],
  "revenueData": [...]
}
```

---

## 7. DELIVERY/AGENT ENDPOINTS

### 7.1 Get All Deliveries
```http
GET /api/deliveries
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 7.2 Get Delivery by ID
```http
GET /api/deliveries/{id}
Authorization: Bearer <token>

Response: 200 OK
```

### 7.3 Get Delivery by Order ID
```http
GET /api/deliveries/order/{orderId}
Authorization: Bearer <token>

Response: 200 OK
```

### 7.4 Get Deliveries by Agent
```http
GET /api/deliveries/agent/{agentId}
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 7.5 Assign Delivery
```http
POST /api/deliveries/assign
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "orderId": 1,
  "pickupAddress": "123 Restaurant St",
  "deliveryAddress": "456 Customer St",
  "deliveryNotes": "Ring doorbell"
}

Response: 201 Created
```

### 7.6 Update Delivery Status
```http
PUT /api/deliveries/{id}/status
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "status": "PICKED_UP"  // ASSIGNED, PICKED_UP, IN_TRANSIT, DELIVERED, CANCELLED
}

Response: 200 OK
```

### 7.7 Cancel Delivery
```http
POST /api/deliveries/{id}/cancel
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "reason": "Customer not available"
}

Response: 200 OK
```

---

## 8. AGENT-SPECIFIC ENDPOINTS

### 8.1 Get Active Deliveries
```http
GET /api/agents/{agentId}/deliveries/active
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 8.2 Get Delivery History
```http
GET /api/agents/{agentId}/deliveries/history?limit=20
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 8.3 Accept Delivery
```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/accept
Authorization: Bearer <token>

Response: 200 OK
```

### 8.4 Reject Delivery
```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/reject
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "reason": "Too far"
}

Response: 200 OK
```

### 8.5 Arrive at Pickup
```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-pickup
Authorization: Bearer <token>

Response: 200 OK
```

### 8.6 Pickup Order
```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/pickup
Authorization: Bearer <token>

Response: 200 OK
```

### 8.7 Arrive at Delivery
```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-delivery
Authorization: Bearer <token>

Response: 200 OK
```

### 8.8 Complete Delivery
```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/complete
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "notes": "Delivered successfully"
}

Response: 200 OK
```

### 8.9 Toggle Agent Status
```http
PUT /api/agents/{agentId}/status?status=AVAILABLE
Authorization: Bearer <token>

Query Params:
- status: AVAILABLE | OFFLINE | BUSY

Response: 200 OK
```

### 8.10 Get Agent Earnings
```http
GET /api/agents/{agentId}/earnings
Authorization: Bearer <token>

Response: 200 OK
{
  "todayEarnings": 125.50,
  "weekEarnings": 850.00,
  "monthEarnings": 3200.00,
  "totalDeliveries": 45,
  "avgRating": 4.7
}
```

---

## 9. PAYMENT ENDPOINTS

### 9.1 Get Payment Options
```http
GET /api/payments/options
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "id": 1,
    "name": "Credit Card",
    "type": "CARD",
    "enabled": true
  },
  {
    "id": 2,
    "name": "Cash on Delivery",
    "type": "CASH",
    "enabled": true
  }
]
```

### 9.2 Create Payment
```http
POST /api/payments
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "orderId": 1,
  "amount": 28.97,
  "paymentMethod": "CARD",
  "paymentOptionId": 1
}

Response: 200 OK
{
  "id": 1,
  "orderId": 1,
  "amount": 28.97,
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00"
}
```

### 9.3 Get Payment by ID
```http
GET /api/payments/{paymentId}
Authorization: Bearer <token>

Response: 200 OK
```

### 9.4 Get Payments by Order
```http
GET /api/payments/order/{orderId}
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 9.5 Get All Payments (ADMIN only)
```http
GET /api/payments
Authorization: Bearer <token>

Response: 200 OK
[...]
```

---

## 10. ADMIN ENDPOINTS

### 10.1 Get System Stats
```http
GET /api/admin/stats
Authorization: Bearer <token>

Response: 200 OK
{
  "totalUsers": 1250,
  "totalRestaurants": 45,
  "activeOrders": 23,
  "totalRevenue": 125000.50,
  "usersByRole": {
    "CUSTOMER": 1000,
    "OWNER": 40,
    "AGENT": 200,
    "ADMIN": 10
  }
}
```

### 10.2 Get Service Health
```http
GET /api/admin/health
Authorization: Bearer <token>

Response: 200 OK
{
  "services": [
    {
      "name": "user-service",
      "status": "UP",
      "responseTime": 45,
      "lastCheck": "2024-01-15T10:30:00"
    },
    {
      "name": "restaurant-service",
      "status": "UP",
      "responseTime": 32,
      "lastCheck": "2024-01-15T10:30:00"
    }
  ]
}
```

### 10.3 Get All Users (Paginated)
```http
GET /api/admin/users?page=0&size=20
Authorization: Bearer <token>

Response: 200 OK
{
  "content": [...],
  "totalPages": 5,
  "totalElements": 100,
  "size": 20,
  "number": 0
}
```

### 10.4 Get User by ID
```http
GET /api/admin/users/{id}
Authorization: Bearer <token>

Response: 200 OK
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "CUSTOMER",
  "createdAt": "2024-01-15T10:30:00"
}
```

### 10.5 Search Users
```http
GET /api/admin/users/search?query=john&role=CUSTOMER
Authorization: Bearer <token>

Query Params:
- query: search term (optional)
- role: CUSTOMER | OWNER | AGENT | ADMIN (optional)

Response: 200 OK
[...]
```

### 10.6 Update User Role
```http
PUT /api/admin/users/{id}/role
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "role": "OWNER"
}

Response: 200 OK
```

### 10.7 Delete User
```http
DELETE /api/admin/users/{id}
Authorization: Bearer <token>

Response: 200 OK
{
  "message": "User deleted successfully"
}
```

---

## 11. CAMPAIGN ENDPOINTS (ADMIN only)

### 11.1 Get All Campaigns
```http
GET /api/campaigns
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 11.2 Get Campaign by ID
```http
GET /api/campaigns/{id}
Authorization: Bearer <token>

Response: 200 OK
```

### 11.3 Create Campaign
```http
POST /api/campaigns
Authorization: Bearer <token>
Content-Type: application/json
X-User-Id: 1

Request Body:
{
  "name": "Summer Sale",
  "templateId": 1,
  "segmentType": "ALL_CUSTOMERS",
  "scheduledAt": "2024-06-01T10:00:00"
}

Response: 201 Created
```

### 11.4 Update Campaign
```http
PUT /api/campaigns/{id}
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "Updated Campaign",
  "templateId": 1,
  "segmentType": "ACTIVE_CUSTOMERS"
}

Response: 200 OK
```

### 11.5 Delete Campaign
```http
DELETE /api/campaigns/{id}
Authorization: Bearer <token>

Response: 204 No Content
```

### 11.6 Schedule Campaign
```http
POST /api/campaigns/{id}/schedule?scheduledAt=2024-06-01T10:00:00
Authorization: Bearer <token>

Response: 200 OK
```

### 11.7 Send Campaign Now
```http
POST /api/campaigns/{id}/send
Authorization: Bearer <token>

Response: 200 OK
```

### 11.8 Cancel Campaign
```http
POST /api/campaigns/{id}/cancel
Authorization: Bearer <token>

Response: 200 OK
```

### 11.9 Get Campaign Analytics
```http
GET /api/campaigns/{id}/analytics
Authorization: Bearer <token>

Response: 200 OK
{
  "campaignId": 1,
  "sentCount": 1250,
  "openRate": 45.2,
  "clickRate": 12.5,
  "conversionRate": 3.8,
  "revenue": 4250.50
}
```

### 11.10 Preview Segment
```http
POST /api/campaigns/preview-segment
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "segmentType": "ACTIVE_CUSTOMERS"
}

Response: 200 OK
{
  "count": 850,
  "sampleUsers": [...]
}
```

---

## 12. TEMPLATE ENDPOINTS (ADMIN only)

### 12.1 Get All Templates
```http
GET /api/templates
Authorization: Bearer <token>

Response: 200 OK
[...]
```

### 12.2 Get Template by ID
```http
GET /api/templates/{id}
Authorization: Bearer <token>

Response: 200 OK
```

### 12.3 Create Template
```http
POST /api/templates
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "Welcome Email",
  "subject": "Welcome to FoodExpress!",
  "body": "Hello {{name}}, welcome to our platform!",
  "type": "EMAIL"
}

Response: 201 Created
```

### 12.4 Update Template
```http
PUT /api/templates/{id}
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "Updated Template",
  "subject": "Updated Subject",
  "body": "Updated body",
  "type": "EMAIL"
}

Response: 200 OK
```

### 12.5 Delete Template
```http
DELETE /api/templates/{id}
Authorization: Bearer <token>

Response: 204 No Content
```

### 12.6 Preview Template
```http
POST /api/templates/{id}/preview
Authorization: Bearer <token>
Content-Type: application/json

Request Body:
{
  "name": "John Doe",
  "orderNumber": "12345"
}

Response: 200 OK
"Hello John Doe, your order #12345 is confirmed!"
```

---

## Error Responses

All endpoints may return these error responses:

### 400 Bad Request
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/orders"
}
```

### 401 Unauthorized
```json
{
  "error": "Missing authorization header"
}
```

### 403 Forbidden
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/admin/users"
}
```

### 404 Not Found
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Restaurant not found",
  "path": "/api/restaurants/999"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/orders"
}
```

---

## Testing with cURL

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@fooddel.com","password":"customer123"}'
```

### Get Restaurants (with token)
```bash
curl -X GET http://localhost:8080/api/restaurants \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "restaurantId": 1,
    "items": [{"menuItemId": 1, "quantity": 2, "price": 12.99}],
    "deliveryAddress": "123 Main St",
    "paymentMethod": "CARD",
    "totalAmount": 28.97
  }'
```

---

**Total Endpoints: 80+**
- Authentication: 3
- Restaurants: 7
- Menu: 6
- Orders: 7
- Tracking: 3
- Owner Dashboard: 3
- Deliveries: 7
- Agent Operations: 10
- Payments: 5
- Admin: 7
- Campaigns: 10
- Templates: 6

This reference covers all backend API endpoints available for frontend integration.
