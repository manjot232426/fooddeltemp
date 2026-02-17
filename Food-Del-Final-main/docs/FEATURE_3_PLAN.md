# Feature 3: Order Tracking for Customers - Implementation Plan

## Current State Analysis

### ✅ Already Implemented:
1. Order creation endpoint
2. Get orders by customer endpoint
3. Order status updates
4. Order status enum with proper states
5. Kafka events for order status changes

### ❌ Missing (To Implement):
1. Real-time order tracking endpoint
2. WebSocket support for live status updates
3. Customer-facing tracking UI endpoints
4. Order timeline/history tracking
5. Estimated delivery time
6. Current location tracking integration

## Implementation Strategy

### Phase 1: Enhanced Order Tracking Endpoints
1. **Order Tracking DTO** - Detailed tracking information
2. **Order Timeline** - Track status change history
3. **Customer Tracking Controller** - Customer-specific endpoints

### Phase 2: Real-Time Updates via WebSocket
1. **WebSocket Configuration** - Enable STOMP over WebSocket
2. **Order Status Broadcaster** - Broadcast status changes to subscribed clients
3. **Kafka Consumer Integration** - Listen to order events and broadcast

### Phase 3: Delivery Integration
1. **Delivery Agent Location** - Get agent location from delivery service
2. **Estimated Time** - Calculate ETA based on delivery status
3. **Tracking Response** - Comprehensive tracking info

## Files to Create

### DTOs (3 files):
1. `OrderTrackingResponse.java` - Complete tracking information
2. `OrderTimelineEvent.java` - Status change history
3. `DeliveryTrackingInfo.java` - Delivery agent and location info

### Entities (1 file):
1. `OrderStatusHistory.java` - Track all status changes

### Repository (1 file):
1. `OrderStatusHistoryRepository.java` - Query status history

### Service (1 file):
1. `OrderTrackingService.java` - Tracking business logic

### Controller (1 file):
1. `OrderTrackingController.java` - Customer tracking endpoints

### WebSocket (2 files):
1. `WebSocketConfig.java` - WebSocket configuration
2. `OrderStatusBroadcaster.java` - Broadcast status updates

### Kafka (1 file):
1. Update `OrderEventProducer.java` - Trigger WebSocket broadcasts

## API Endpoints to Add

### Customer Tracking Endpoints:
```
GET /api/tracking/order/{orderId}
- Get complete tracking information for an order
- Includes: current status, timeline, delivery agent, location, ETA

GET /api/tracking/customer/{customerId}/active
- Get all active orders for a customer
- Active = not DELIVERED or CANCELLED

GET /api/tracking/order/{orderId}/timeline
- Get detailed status change history
- Shows who changed status and when

GET /api/tracking/order/{orderId}/delivery
- Get delivery-specific information
- Agent details, current location, ETA
```

### WebSocket Endpoints:
```
SUBSCRIBE /topic/order/{orderId}
- Subscribe to real-time updates for specific order

SUBSCRIBE /topic/customer/{customerId}
- Subscribe to updates for all customer's orders
```

## Database Changes

### New Table: order_status_history
```sql
CREATE TABLE order_status_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_by VARCHAR(100),
    changed_at TIMESTAMP NOT NULL,
    notes TEXT,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);
```

## Dependencies to Add

```xml
<!-- WebSocket Support -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- Already have Spring Web and Kafka -->
```

## Implementation Order

1. ✅ Create DTOs (OrderTrackingResponse, OrderTimelineEvent, DeliveryTrackingInfo)
2. ✅ Create OrderStatusHistory entity
3. ✅ Create OrderStatusHistoryRepository
4. ✅ Update OrderService to record status history
5. ✅ Create OrderTrackingService
6. ✅ Create OrderTrackingController
7. ✅ Add WebSocket dependencies to pom.xml
8. ✅ Create WebSocketConfig
9. ✅ Create OrderStatusBroadcaster
10. ✅ Update Kafka consumers to trigger broadcasts
11. ✅ Create test script

## Testing Strategy

### Test Script: `test-order-tracking.ps1`
1. Create order as customer
2. Get tracking information
3. Update order status (simulate restaurant/delivery)
4. Verify timeline shows all changes
5. Get active orders for customer
6. Test WebSocket subscription (manual test)

## Success Criteria

- ✅ Customers can track their orders in real-time
- ✅ Order timeline shows complete history
- ✅ WebSocket broadcasts status changes automatically
- ✅ Integration with delivery service for location tracking
- ✅ Estimated delivery time calculation
- ✅ Customer can see all active orders

## Next Steps After Feature 3

Feature 4: Promotional Messages
- Marketing campaigns
- Promotional notifications
- Customer segmentation
