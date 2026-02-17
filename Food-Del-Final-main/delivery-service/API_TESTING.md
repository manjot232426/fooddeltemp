# Delivery Service - API Testing Guide

This document provides curl commands and Postman examples for testing all delivery service endpoints.

## Base URLs
- **Via API Gateway**: `http://localhost:8080/api/deliveries`
- **Direct Service**: `http://localhost:8086/api/deliveries`

---

## API Endpoints

### 1. Get All Deliveries
```bash
curl -X GET http://localhost:8080/api/deliveries
```

**Expected Response:**
```json
[
  {
    "id": 1,
    "orderId": 100,
    "agentId": 101,
    "restaurantId": null,
    "customerId": null,
    "status": "ASSIGNED",
    "pickupAddress": "123 Restaurant St",
    "deliveryAddress": "456 Customer Ave",
    "assignedAt": "2026-02-10T10:00:00",
    "deliveredAt": null
  }
]
```

---

### 2. Get Delivery by ID
```bash
curl -X GET http://localhost:8080/api/deliveries/1
```

---

### 3. Get Delivery by Order ID
```bash
curl -X GET http://localhost:8080/api/deliveries/order/100
```

---

### 4. Get Deliveries by Agent ID
```bash
curl -X GET http://localhost:8080/api/deliveries/agent/101
```

---

### 5. Assign Delivery (Manual)
```bash
curl -X POST http://localhost:8080/api/deliveries/assign \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 200,
    "pickupAddress": "789 Pizza Place",
    "deliveryAddress": "321 Home Street"
  }'
```

**Expected Response:**
```json
{
  "id": 2,
  "orderId": 200,
  "agentId": 102,
  "status": "ASSIGNED",
  "pickupAddress": "789 Pizza Place",
  "deliveryAddress": "321 Home Street",
  "assignedAt": "2026-02-10T10:05:00"
}
```

---

### 6. Update Delivery Status
```bash
curl -X PUT http://localhost:8080/api/deliveries/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_TRANSIT"}'
```

**Valid Status Values:**
- `ASSIGNED`
- `IN_TRANSIT`
- `DELIVERED`
- `CANCELLED`

---

## Testing Workflow

### Complete Delivery Flow
```bash
# 1. Assign a new delivery
curl -X POST http://localhost:8080/api/deliveries/assign \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 300,
    "pickupAddress": "111 Burger Joint",
    "deliveryAddress": "222 Customer Rd"
  }'

# 2. Get the delivery by order ID
curl -X GET http://localhost:8080/api/deliveries/order/300

# 3. Update to IN_TRANSIT
curl -X PUT http://localhost:8080/api/deliveries/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_TRANSIT"}'

# 4. Update to DELIVERED
curl -X PUT http://localhost:8080/api/deliveries/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "DELIVERED"}'

# 5. Verify final state
curl -X GET http://localhost:8080/api/deliveries/1
```

---

## Error Scenarios

### 404 - Delivery Not Found
```bash
curl -X GET http://localhost:8080/api/deliveries/999
```

**Expected Response:**
```json
{
  "timestamp": "2026-02-10T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Delivery not found with id: 999",
  "path": "/api/deliveries/999"
}
```

---

## Postman Collection

Import this JSON into Postman:

```json
{
  "info": {
    "name": "Delivery Service API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Get All Deliveries",
      "request": {
        "method": "GET",
        "url": "http://localhost:8080/api/deliveries"
      }
    },
    {
      "name": "Get Delivery by ID",
      "request": {
        "method": "GET",
        "url": "http://localhost:8080/api/deliveries/1"
      }
    },
    {
      "name": "Assign Delivery",
      "request": {
        "method": "POST",
        "url": "http://localhost:8080/api/deliveries/assign",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"orderId\": 100,\n  \"pickupAddress\": \"123 Restaurant St\",\n  \"deliveryAddress\": \"456 Customer Ave\"\n}"
        }
      }
    },
    {
      "name": "Update Status",
      "request": {
        "method": "PUT",
        "url": "http://localhost:8080/api/deliveries/1/status",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"status\": \"IN_TRANSIT\"\n}"
        }
      }
    }
  ]
}
```
