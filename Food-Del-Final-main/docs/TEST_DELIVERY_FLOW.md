# Test Complete Delivery Flow

## What Was Fixed

The delivery service now listens to `order-events` topic and creates a delivery record when an order status changes to `READY`.

**Changes Made:**
- Updated `OrderEventListener.java` to handle `STATUS_CHANGED` events
- Creates delivery when status = `READY`
- Automatically assigns to available agent

## How to Apply the Fix

```powershell
.\rebuild-delivery.ps1
```

This will:
1. Build the delivery service with the new code
2. Restart the container
3. Wait for it to be ready

## Complete Test Flow

### Step 1: Create Order (Customer)
1. Login as: `customer@fooddel.com` / `password`
2. Go to: http://localhost:3000/restaurants
3. Select a restaurant
4. Add items to cart
5. Checkout
6. Complete payment
7. Note the order ID

### Step 2: Confirm Order (Owner)
1. Logout and login as: `owner@fooddel.com` / `password`
2. Go to: http://localhost:3000/owner/orders
3. Find the new order
4. Update status through dropdown:
   - PENDING → CONFIRMED
   - CONFIRMED → PREPARING
   - PREPARING → READY ⭐ (This triggers delivery creation)

### Step 3: Check Delivery (Agent)
1. Logout and login as: `agent@fooddel.com` / `password`
2. Go to: http://localhost:3000/agent/queue
3. You should now see the delivery!
4. Click "Accept" to accept the delivery
5. Go to: http://localhost:3000/agent/active
6. Mark as "Picked Up"
7. Mark as "Delivered"

### Step 4: Verify (Customer)
1. Login as customer again
2. Go to: http://localhost:3000/orders
3. Check order status - should show "DELIVERED"

## What Happens Behind the Scenes

```
Owner marks order as READY
    ↓
Order Service publishes event to Kafka
    Topic: "order-events"
    Event: { eventType: "STATUS_CHANGED", status: "READY", orderId: 1, ... }
    ↓
Delivery Service listens to event
    ↓
Creates Delivery record
    ↓
Assigns to available agent
    ↓
Agent sees delivery in queue
```

## Troubleshooting

### Delivery Not Appearing in Agent Queue

**Check Kafka:**
```powershell
docker-compose logs kafka | Select-String "order-events"
```

**Check Delivery Service Logs:**
```powershell
docker-compose logs delivery-service | Select-String "Order.*READY"
```

Should see:
```
Order 1 is READY, creating delivery assignment
Delivery created and assigned for Order ID: 1
```

**Check Order Service Logs:**
```powershell
docker-compose logs order-service | Select-String "Publishing order event"
```

Should see:
```
Publishing order event: STATUS_CHANGED for order: 1
```

### Agent Not Available

Make sure an agent exists and is AVAILABLE:

```sql
-- Connect to MySQL
docker exec -it mysqldb mysql -uroot -proot

-- Check agents
USE delivery_db;
SELECT * FROM delivery_agents;

-- If no agents, the seeded agent should exist
-- Agent ID 4 is linked to user agent@fooddel.com
```

### Order Status Not Updating

Check browser console for errors. The dropdown should only show valid transitions.

## Expected Results

After following all steps:

- ✅ Order created by customer
- ✅ Order confirmed by owner
- ✅ Order marked as READY
- ✅ Delivery record created automatically
- ✅ Delivery appears in agent queue
- ✅ Agent can accept and complete delivery
- ✅ Customer sees final status

## Database Verification

```sql
-- Check order status
SELECT id, order_status, delivery_address FROM order_db.orders WHERE id = 1;

-- Check delivery record
SELECT * FROM delivery_db.deliveries WHERE order_id = 1;

-- Check agent assignment
SELECT d.id, d.order_id, d.status, da.name as agent_name
FROM delivery_db.deliveries d
LEFT JOIN delivery_db.delivery_agents da ON d.agent_id = da.id
WHERE d.order_id = 1;
```

## Notes

- The pickup address is currently set to "Restaurant Location" (placeholder)
- In production, you'd fetch the actual restaurant address from the restaurant service
- The delivery is automatically assigned to an available agent
- If no agents are available, the delivery will be created but unassigned

## Next Steps

After confirming this works:
1. Add restaurant address fetching (call restaurant service)
2. Improve agent assignment algorithm
3. Add delivery notifications
4. Add real-time tracking updates

