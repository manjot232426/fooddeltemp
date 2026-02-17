# Phase 1: Agent Core Experience - API Documentation

## Overview
This document describes the new Agent-focused APIs implemented in Phase 1 of the Delivery Management enhancement.

## New Features Implemented

### 1. Enhanced Delivery Lifecycle
Added new delivery statuses to track the complete journey:
- `PENDING` - Order created, waiting for assignment
- `ASSIGNED` - Assigned to agent, waiting for acceptance
- `ACCEPTED` - Agent accepted the delivery
- `REJECTED` - Agent rejected the delivery
- `ARRIVED_AT_PICKUP` - Agent arrived at restaurant
- `PICKED_UP` - Agent picked up the order
- `ARRIVED_AT_DELIVERY` - Agent arrived at customer location
- `IN_TRANSIT` - On the way to customer
- `DELIVERED` - Successfully delivered
- `CANCELLED` - Delivery cancelled

### 2. New Entity Fields
Added to `Delivery` entity:
- `acceptedAt` - When agent accepted
- `arrivedAtPickupAt` - When agent arrived at restaurant
- `pickedUpAt` - When order was picked up
- `arrivedAtDeliveryAt` - When agent arrived at customer
- `rejectionReason` - Why agent rejected
- `customerPhone` - Customer contact
- `restaurantPhone` - Restaurant contact

---

## API Endpoints

### Agent Delivery Management

#### 1. Get Active Deliveries
Get all active (in-progress) deliveries for an agent.

```http
GET /api/agents/{agentId}/deliveries/active
```

**Response:**
```json
[
  {
    "id": 1,
    "orderId": 123,
    "pickupAddress": "123 Restaurant St",
    "deliveryAddress": "456 Customer Ave",
    "deliveryNotes": "Ring doorbell twice",
    "status": "ACCEPTED",
    "assignedAt": "2026-02-11T10:00:00",
    "pickedUpAt": null,
    "deliveredAt": null,
    "distanceKm": 5.2,
    "deliveryCost": 8.74,
    "customerPhone": "555-0123",
    "restaurantPhone": "555-0456"
  }
]
```

#### 2. Get Delivery History
Get completed deliveries for an agent.

```http
GET /api/agents/{agentId}/deliveries/history?limit=20
```

**Query Parameters:**
- `limit` (optional, default: 20) - Number of deliveries to return

**Response:** Same as active deliveries

#### 3. Accept Delivery
Agent accepts an assigned delivery.

```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/accept
```

**Response:**
```json
{
  "id": 1,
  "orderId": 123,
  "agentId": 1,
  "status": "ACCEPTED",
  "assignedAt": "2026-02-11T10:00:00",
  "deliveredAt": null,
  ...
}
```

**Business Rules:**
- Delivery must be in `ASSIGNED` status
- Only the assigned agent can accept
- Status changes to `ACCEPTED`

#### 4. Reject Delivery
Agent rejects an assigned delivery.

```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/reject
```

**Request Body:**
```json
{
  "reason": "Too far from current location"
}
```

**Response:** Standard delivery response

**Business Rules:**
- Delivery must be in `ASSIGNED` status
- Agent status changes back to `AVAILABLE`
- Delivery marked as `REJECTED`
- System should reassign to another agent (TODO)

#### 5. Arrive at Pickup
Agent marks arrival at restaurant.

```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-pickup
```

**Response:** Standard delivery response

**Business Rules:**
- Delivery must be in `ACCEPTED` status
- Status changes to `ARRIVED_AT_PICKUP`

#### 6. Pickup Order
Agent picks up the order from restaurant.

```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/pickup
```

**Response:** Standard delivery response

**Business Rules:**
- Delivery must be in `ARRIVED_AT_PICKUP` or `ACCEPTED` status
- Status changes to `PICKED_UP`

#### 7. Arrive at Delivery
Agent marks arrival at customer location.

```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-delivery
```

**Response:** Standard delivery response

**Business Rules:**
- Delivery must be in `PICKED_UP` or `IN_TRANSIT` status
- Status changes to `ARRIVED_AT_DELIVERY`

#### 8. Complete Delivery
Agent marks delivery as completed.

```http
POST /api/agents/{agentId}/deliveries/{deliveryId}/complete
```

**Request Body (optional):**
```json
{
  "notes": "Left at front door as requested"
}
```

**Response:** Standard delivery response

**Business Rules:**
- Delivery must be in `ARRIVED_AT_DELIVERY`, `PICKED_UP`, or `IN_TRANSIT` status
- Status changes to `DELIVERED`
- Agent status changes back to `AVAILABLE`
- Delivery timestamp recorded

---

### Agent Status Management

#### 9. Toggle Agent Status
Change agent availability status.

```http
PUT /api/agents/{agentId}/status?status=AVAILABLE
```

**Query Parameters:**
- `status` - One of: `AVAILABLE`, `BUSY`, `OFFLINE`

**Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "phone": "555-0101",
  "status": "AVAILABLE"
}
```

**Business Rules:**
- Cannot go `OFFLINE` if there are active deliveries
- `BUSY` is automatically set when delivery is assigned

---

### Agent Earnings

#### 10. Get Agent Earnings
Get earnings summary for an agent.

```http
GET /api/agents/{agentId}/earnings
```

**Response:**
```json
{
  "agentId": 1,
  "todayEarnings": 45.50,
  "todayDeliveries": 6,
  "weekEarnings": 312.75,
  "weekDeliveries": 42,
  "monthEarnings": 1250.00,
  "monthDeliveries": 168,
  "averageEarningsPerDelivery": 7.44
}
```

**Calculations:**
- Today: Current day (00:00 to 23:59)
- Week: Monday to Sunday of current week
- Month: First to last day of current month
- Only counts `DELIVERED` status deliveries

---

## Testing Guide

### Test Scenario 1: Complete Delivery Flow

1. **Assign Delivery** (existing endpoint)
```bash
curl -X POST http://localhost:8086/api/deliveries/assign \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 123,
    "pickupAddress": "123 Restaurant St",
    "deliveryAddress": "456 Customer Ave",
    "deliveryNotes": "Ring doorbell"
  }'
```

2. **Agent Accepts**
```bash
curl -X POST http://localhost:8086/api/agents/1/deliveries/1/accept
```

3. **Agent Arrives at Restaurant**
```bash
curl -X POST http://localhost:8086/api/agents/1/deliveries/1/arrive-pickup
```

4. **Agent Picks Up Order**
```bash
curl -X POST http://localhost:8086/api/agents/1/deliveries/1/pickup
```

5. **Agent Arrives at Customer**
```bash
curl -X POST http://localhost:8086/api/agents/1/deliveries/1/arrive-delivery
```

6. **Agent Completes Delivery**
```bash
curl -X POST http://localhost:8086/api/agents/1/deliveries/1/complete \
  -H "Content-Type: application/json" \
  -d '{"notes": "Delivered successfully"}'
```

### Test Scenario 2: Agent Rejects Delivery

1. Assign delivery (as above)
2. **Agent Rejects**
```bash
curl -X POST http://localhost:8086/api/agents/1/deliveries/1/reject \
  -H "Content-Type: application/json" \
  -d '{"reason": "Too far away"}'
```

### Test Scenario 3: Check Agent Dashboard

1. **Get Active Deliveries**
```bash
curl http://localhost:8086/api/agents/1/deliveries/active
```

2. **Get Delivery History**
```bash
curl http://localhost:8086/api/agents/1/deliveries/history?limit=10
```

3. **Get Earnings**
```bash
curl http://localhost:8086/api/agents/1/earnings
```

4. **Toggle Status**
```bash
curl -X PUT "http://localhost:8086/api/agents/1/status?status=OFFLINE"
```

---

## Error Handling

All endpoints return standard error responses:

```json
{
  "timestamp": "2026-02-11T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Delivery cannot be accepted in current status: DELIVERED",
  "path": "/api/agents/1/deliveries/1/accept"
}
```

**Common Error Codes:**
- `400 Bad Request` - Invalid state transition or validation error
- `404 Not Found` - Delivery or agent not found
- `500 Internal Server Error` - Unexpected error

---

## Real-time Updates

All delivery status changes trigger:
1. **Kafka Event** - Published to `delivery-status-events` topic
2. **WebSocket Event** - Sent to `/topic/deliveries` channel

Frontend can subscribe to receive real-time updates:
```javascript
stompClient.subscribe('/topic/deliveries', (message) => {
  const event = JSON.parse(message.body);
  console.log('Delivery updated:', event);
});
```

---

## Next Steps (Phase 2)

1. Real-time location tracking
2. Delivery time estimation
3. Smart agent assignment based on proximity
4. Photo proof of delivery
5. Issue reporting system

---

## Database Migration

The new fields will be automatically added by Hibernate when the service starts (using `ddl-auto: update`).

If you need manual migration:
```sql
ALTER TABLE deliveries ADD COLUMN accepted_at TIMESTAMP;
ALTER TABLE deliveries ADD COLUMN arrived_at_pickup_at TIMESTAMP;
ALTER TABLE deliveries ADD COLUMN picked_up_at TIMESTAMP;
ALTER TABLE deliveries ADD COLUMN arrived_at_delivery_at TIMESTAMP;
ALTER TABLE deliveries ADD COLUMN rejection_reason VARCHAR(500);
ALTER TABLE deliveries ADD COLUMN customer_phone VARCHAR(20);
ALTER TABLE deliveries ADD COLUMN restaurant_phone VARCHAR(20);
```
