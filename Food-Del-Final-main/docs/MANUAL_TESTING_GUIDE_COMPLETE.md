# Complete Manual Testing Guide - Food Delivery System

## Prerequisites

### 1. Services Running
Ensure all services are running:
```powershell
# Check Docker containers
docker-compose ps

# Should see all services as "Up":
# - mysqldb
# - kafka
# - zookeeper
# - eureka-server
# - api-gateway
# - user-service
# - restaurant-service
# - order-service
# - payment-service
# - delivery-service
# - notification-service
```

### 2. Frontend Running
```powershell
cd frontend
npm run dev
```
Should be accessible at: http://localhost:3000

### 3. Verify Eureka
Open: http://localhost:8761
- All services should show as "UP"
- Look for: API-GATEWAY, USER-SERVICE, DELIVERY-SERVICE, etc.

---

## Testing Flow Overview

```
1. Setup Test Data (Database)
   ↓
2. Test Customer Flow (Create Order)
   ↓
3. Test Owner Flow (Confirm Order)
   ↓
4. Test Agent Flow (Deliver Order)
   ↓
5. Test Admin Flow (Monitor System)
```

---

## Phase 1: Setup Test Data

### Step 1.1: Create Test Users

**Option A: Use DataSeeder (Automatic)**
The services should auto-create test users on startup. Check logs:
```powershell
docker-compose logs user-service | Select-String -Pattern "DataSeeder"
```

**Option B: Manual SQL (If needed)**
```powershell
# Connect to MySQL
docker exec -it mysqldb mysql -uroot -proot

# Switch to user database
USE user_db;

# Check existing users
SELECT id, name, email, role FROM users;

# If no agent user exists, create one:
INSERT INTO users (name, email, password, role, created_at, updated_at)
VALUES (
  'Test Agent',
  'agent@fooddel.com',
  '$2a$10$YourBcryptHashedPassword',  -- Use actual bcrypt hash
  'AGENT',
  NOW(),
  NOW()
);
```

**Default Test Users:**
- Customer: `customer@fooddel.com` / `password`
- Owner: `owner@fooddel.com` / `password`
- Agent: `agent@fooddel.com` / `password`
- Admin: `admin@fooddel.com` / `password`

### Step 1.2: Create Test Restaurant

**Login as Owner:**
1. Go to http://localhost:3000/login
2. Email: `owner@fooddel.com`
3. Password: `password`
4. Should redirect to Owner Dashboard

**Create Restaurant:**
1. Click "Restaurants" in navigation
2. Click "Add Restaurant" button
3. Fill in details:
   - Name: "Test Restaurant"
   - Address: "123 Main St, City"
   - Phone: "+1234567890"
   - Cuisine: "Italian"
   - Description: "Test restaurant for delivery"
4. Click "Create"
5. Note the restaurant ID (shown in URL or list)

**Add Menu Items:**
1. Click on the restaurant
2. Click "Add Menu Item"
3. Add item 1:
   - Name: "Margherita Pizza"
   - Description: "Classic pizza"
   - Price: 12.99
   - Category: "Main"
   - Available: Yes
4. Add item 2:
   - Name: "Caesar Salad"
   - Description: "Fresh salad"
   - Price: 8.99
   - Category: "Appetizer"
   - Available: Yes
5. Click "Save" for each

### Step 1.3: Verify Data in Database

```powershell
docker exec -it mysqldb mysql -uroot -proot

# Check restaurants
USE restaurant_db;
SELECT id, name, owner_id, active FROM restaurants;
SELECT id, name, price, restaurant_id FROM menu_items;

# Check users
USE user_db;
SELECT id, name, email, role FROM users;
```

---

## Phase 2: Test Customer Flow (Create Order)

### Step 2.1: Customer Login
1. **Logout** if logged in as owner
2. Go to http://localhost:3000/login
3. Email: `customer@fooddel.com`
4. Password: `password`
5. Should redirect to restaurant list

### Step 2.2: Browse Restaurants
1. Should see "Test Restaurant" in the list
2. Click on the restaurant card
3. Should see menu items:
   - Margherita Pizza - $12.99
   - Caesar Salad - $8.99

### Step 2.3: Add Items to Cart
1. Click "Add to Cart" on Margherita Pizza
2. Click "Add to Cart" on Caesar Salad
3. Cart icon should show "2 items"
4. Click cart icon to view cart

### Step 2.4: Checkout
1. Click "Proceed to Checkout"
2. Fill in delivery details:
   - Address: "456 Oak Ave, Apt 3B"
   - Phone: "+1234567891"
   - Notes: "Ring doorbell"
3. Select payment method: "Credit Card"
4. Click "Place Order"

### Step 2.5: Verify Order Created
**In Browser:**
- Should redirect to order tracking page
- Should see order status: "PENDING"
- Note the Order ID

**In Database:**
```powershell
docker exec -it mysqldb mysql -uroot -proot

USE order_db;
SELECT id, customer_id, restaurant_id, status, total_amount, created_at 
FROM orders 
ORDER BY created_at DESC 
LIMIT 1;

# Note the order ID
```

**Check Logs:**
```powershell
# Order service should log order creation
docker-compose logs order-service | Select-String -Pattern "Order created"

# Payment service should process payment
docker-compose logs payment-service | Select-String -Pattern "Payment"
```

---

## Phase 3: Test Owner Flow (Confirm Order)

### Step 3.1: Owner Login
1. Logout as customer
2. Login as owner: `owner@fooddel.com` / `password`
3. Should redirect to Owner Dashboard

### Step 3.2: View Incoming Orders
1. Click "Orders" in navigation
2. Should see the new order with status "PENDING"
3. Order details should show:
   - Customer name
   - Items ordered
   - Total amount
   - Delivery address

### Step 3.3: Confirm Order
1. Click on the order
2. Click "Confirm Order" button
3. Status should change to "CONFIRMED"
4. Order should move to "Active Orders" section

### Step 3.4: Mark as Preparing
1. Click "Start Preparing"
2. Status should change to "PREPARING"

### Step 3.5: Mark as Ready
1. After a moment, click "Mark as Ready"
2. Status should change to "READY"
3. Order is now ready for delivery agent pickup

### Step 3.6: Verify in Database
```powershell
docker exec -it mysqldb mysql -uroot -proot

USE order_db;
SELECT id, status, updated_at 
FROM orders 
WHERE id = YOUR_ORDER_ID;

# Status should be 'READY'
```

---

## Phase 4: Test Agent Flow (Deliver Order)

### Step 4.1: Create Delivery Assignment

**Option A: Via Admin Panel (Recommended)**
1. Logout as owner
2. Login as admin: `admin@fooddel.com` / `password`
3. Go to Admin Dashboard
4. Click "Orders" section
5. Find the READY order
6. Click "Assign to Agent"
7. Select agent from dropdown
8. Click "Assign"

**Option B: Via API (Manual)**
```powershell
# Get agent ID
$agentId = 4  # Replace with actual agent user ID

# Get order ID
$orderId = 1  # Replace with actual order ID

# Create delivery assignment
Invoke-RestMethod -Uri "http://localhost:8080/api/deliveries" `
  -Method POST `
  -ContentType "application/json" `
  -Headers @{
    "Authorization" = "Bearer YOUR_ADMIN_TOKEN"
  } `
  -Body (@{
    orderId = $orderId
    agentId = $agentId
    pickupAddress = "123 Main St, City"
    deliveryAddress = "456 Oak Ave, Apt 3B"
  } | ConvertTo-Json)
```

**Verify Delivery Created:**
```powershell
docker exec -it mysqldb mysql -uroot -proot

USE delivery_db;
SELECT id, order_id, agent_id, status, created_at 
FROM deliveries 
ORDER BY created_at DESC 
LIMIT 1;

# Status should be 'ASSIGNED'
```

### Step 4.2: Agent Login
1. Logout as admin
2. Login as agent: `agent@fooddel.com` / `password`
3. Should redirect to Agent Dashboard

### Step 4.3: View Agent Dashboard
**Verify Dashboard Shows:**
- Today's earnings: $0.00 (or previous earnings)
- Today's deliveries: 0 (or previous count)
- Active delivery card (if assigned)
- Available orders section

**Check Browser Console (F12):**
- Should see NO CORS errors
- Should see successful API calls:
  - `GET /api/agents/4/earnings` - 200 OK
  - `GET /api/agents/4/deliveries/active` - 200 OK

### Step 4.4: View Active Delivery
1. Click "Continue" on active delivery card
2. Should navigate to `/agent/active`
3. Should see delivery details:
   - Restaurant name: "Test Restaurant"
   - Restaurant address: "123 Main St, City"
   - Customer name: (from order)
   - Customer address: "456 Oak Ave, Apt 3B"
   - Order items:
     * Margherita Pizza x1
     * Caesar Salad x1
   - Delivery fee: $X.XX
   - Distance: X.X km
   - Estimated time: XX mins

**Verify Data is Real (Not Mock):**
- Restaurant name should be "Test Restaurant" (not "Restaurant")
- Customer name should be actual name (not "Customer")
- Items should show actual menu items (not empty)
- Phone numbers should be real (not "+1234567890")

### Step 4.5: Progress Through Delivery

**Step 1: Arrive at Restaurant**
1. Current status: "ASSIGNED"
2. Click "Arrived at Restaurant" button
3. Status should change to "PICKUP"
4. Map should highlight restaurant location

**Verify in Database:**
```powershell
docker exec -it mysqldb mysql -uroot -proot

USE delivery_db;
SELECT id, status, picked_up_at 
FROM deliveries 
WHERE id = YOUR_DELIVERY_ID;

# Status should be 'PICKED_UP' or similar
```

**Step 2: Pick Up Order**
1. Current status: "PICKUP"
2. Click "Picked Up Order" button
3. Status should change to "IN_TRANSIT"
4. Map should show route to customer

**Step 3: Arrive at Customer**
1. Current status: "IN_TRANSIT"
2. Click "Arrived at Customer" button (if available)
3. Or proceed to complete

**Step 4: Complete Delivery**
1. Click "Complete Delivery" button
2. Optional: Add delivery notes
3. Click "Confirm"
4. Should see success message
5. Should redirect to agent queue or dashboard

### Step 4.6: Verify Completion

**In Database:**
```powershell
docker exec -it mysqldb mysql -uroot -proot

USE delivery_db;
SELECT id, status, delivered_at, delivery_cost 
FROM deliveries 
WHERE id = YOUR_DELIVERY_ID;

# Status should be 'DELIVERED'
# delivered_at should have timestamp

USE order_db;
SELECT id, status 
FROM orders 
WHERE id = YOUR_ORDER_ID;

# Status should be 'DELIVERED'
```

**In Agent Dashboard:**
1. Go back to agent dashboard
2. Today's deliveries should increase by 1
3. Today's earnings should increase by delivery fee
4. Active delivery should be cleared

### Step 4.7: View Delivery History
1. Click "History" in navigation
2. Should see completed delivery
3. Verify details:
   - Order ID
   - Restaurant name
   - Customer address
   - Delivery date/time
   - Earnings amount
   - Distance
   - Rating (default 5 stars)

### Step 4.8: View Earnings
1. Click "Earnings" in navigation
2. Should see:
   - Total earnings updated
   - Deliveries count updated
   - Average per delivery
   - Daily earnings chart
   - Recent deliveries list

---

## Phase 5: Test Admin Flow

### Step 5.1: Admin Login
1. Logout as agent
2. Login as admin: `admin@fooddel.com` / `password`
3. Should redirect to Admin Dashboard

### Step 5.2: View System Overview
**Admin Dashboard Should Show:**
- Total users count
- Total restaurants count
- Total orders count
- Total revenue
- Recent orders list
- System statistics

### Step 5.3: Manage Users
1. Click "Users" in navigation
2. Should see all users:
   - Customers
   - Owners
   - Agents
   - Admins
3. Can view user details
4. Can activate/deactivate users

### Step 5.4: Manage Restaurants
1. Click "Restaurants" in navigation
2. Should see all restaurants
3. Can approve/reject restaurants
4. Can activate/deactivate restaurants

### Step 5.5: View All Orders
1. Click "Orders" in navigation
2. Should see all orders from all restaurants
3. Can filter by status
4. Can view order details
5. Can assign deliveries to agents

### Step 5.6: View Campaigns (Notifications)
1. Click "Campaigns" in navigation
2. Can create promotional campaigns
3. Can view campaign analytics
4. Can manage message templates

---

## Phase 6: End-to-End Verification

### Complete Flow Test
Run through entire flow again to verify:

1. **Customer creates order** → Order appears in database
2. **Owner confirms order** → Status updates
3. **Owner marks ready** → Available for delivery
4. **Admin assigns agent** → Delivery created
5. **Agent accepts** → Delivery status updates
6. **Agent completes** → Order marked delivered
7. **Customer sees status** → Order tracking updates

### Check All Services

**API Gateway:**
```powershell
# Test health
curl http://localhost:8080/actuator/health

# Should return: {"status":"UP"}
```

**User Service:**
```powershell
# Test login
curl -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"email":"agent@fooddel.com","password":"password"}'

# Should return JWT token
```

**Delivery Service:**
```powershell
# Test agent earnings (with token)
curl http://localhost:8080/api/agents/4/earnings `
  -H "Authorization: Bearer YOUR_TOKEN"

# Should return earnings data
```

---

## Common Issues & Solutions

### Issue 1: CORS Errors
**Symptoms:** Browser console shows CORS errors
**Solution:**
```powershell
# Restart API Gateway
docker-compose restart api-gateway

# Clear browser cache
# Hard refresh: Ctrl+Shift+R
```

### Issue 2: 503 Service Unavailable
**Symptoms:** API calls return 503
**Solution:**
```powershell
# Check Eureka
# Open http://localhost:8761
# Verify all services are registered

# Restart services
docker-compose restart delivery-service
```

### Issue 3: No Active Deliveries
**Symptoms:** Agent dashboard shows no deliveries
**Solution:**
- Create an order as customer
- Confirm as owner
- Assign to agent as admin
- Verify in database

### Issue 4: Empty Data
**Symptoms:** Shows "Restaurant" or "Customer" placeholders
**Solution:**
- Check if order service is running
- Check if restaurant service is running
- Verify data enrichment in browser console
- Check for API errors in Network tab

### Issue 5: Authentication Errors
**Symptoms:** Redirects to login or 401 errors
**Solution:**
```powershell
# Clear localStorage
# In browser console:
localStorage.clear()

# Login again
```

---

## Testing Checklist

### Pre-Testing
- [ ] All Docker containers running
- [ ] Eureka shows all services UP
- [ ] Frontend running on port 3000
- [ ] Database has test data
- [ ] Test users exist

### Customer Flow
- [ ] Can login as customer
- [ ] Can browse restaurants
- [ ] Can view menu items
- [ ] Can add items to cart
- [ ] Can checkout
- [ ] Order created successfully
- [ ] Can track order status

### Owner Flow
- [ ] Can login as owner
- [ ] Can view incoming orders
- [ ] Can confirm orders
- [ ] Can mark as preparing
- [ ] Can mark as ready
- [ ] Order status updates correctly

### Agent Flow
- [ ] Can login as agent
- [ ] Dashboard shows real earnings
- [ ] Dashboard shows real delivery count
- [ ] Active delivery shows restaurant name (not "Restaurant")
- [ ] Active delivery shows customer name (not "Customer")
- [ ] Active delivery shows order items (not empty)
- [ ] Can progress through delivery stages
- [ ] Can complete delivery
- [ ] Earnings update after completion
- [ ] History shows completed delivery
- [ ] No CORS errors in console

### Admin Flow
- [ ] Can login as admin
- [ ] Can view all users
- [ ] Can view all restaurants
- [ ] Can view all orders
- [ ] Can assign deliveries
- [ ] Can manage campaigns

### Data Verification
- [ ] Orders in database match UI
- [ ] Deliveries in database match UI
- [ ] Earnings calculations correct
- [ ] Status updates persist
- [ ] Timestamps accurate

---

## Performance Testing

### Load Time Targets
- Dashboard load: < 2 seconds
- Order creation: < 1 second
- Status update: < 500ms
- Page navigation: < 1 second

### Monitor in Browser DevTools
1. Open DevTools (F12)
2. Go to Network tab
3. Reload page
4. Check:
   - Total requests
   - Total load time
   - Failed requests (should be 0)
   - Response times

---

## Success Criteria

### ✅ All Tests Pass When:
1. No CORS errors in console
2. All API calls return 200 OK
3. Real data displays (no "Restaurant" or "Customer" placeholders)
4. Order flow completes end-to-end
5. Agent can complete deliveries
6. Earnings update correctly
7. Database reflects UI changes
8. All services registered in Eureka
9. No 503 or 500 errors
10. Authentication works correctly

---

## Next Steps After Testing

1. **Document Issues**: Note any bugs or problems
2. **Performance Optimization**: Identify slow endpoints
3. **Add More Test Data**: Create multiple restaurants, orders
4. **Test Edge Cases**: Cancel orders, reject deliveries
5. **Load Testing**: Multiple concurrent users
6. **Security Testing**: Try unauthorized access
7. **Mobile Testing**: Test on mobile devices
8. **Browser Testing**: Test on different browsers

---

## Support & Debugging

### View Logs
```powershell
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f delivery-service
docker-compose logs -f api-gateway

# Filter for errors
docker-compose logs | Select-String -Pattern "ERROR|Exception"
```

### Database Queries
```sql
-- Check order status
SELECT id, status, created_at FROM orders ORDER BY created_at DESC LIMIT 10;

-- Check deliveries
SELECT id, order_id, agent_id, status FROM deliveries ORDER BY created_at DESC LIMIT 10;

-- Check agent earnings
SELECT SUM(delivery_cost) as total_earnings 
FROM deliveries 
WHERE agent_id = 4 AND status = 'DELIVERED';
```

### API Testing
```powershell
# Test with curl or Postman
# Get agent earnings
curl http://localhost:8080/api/agents/4/earnings `
  -H "Authorization: Bearer YOUR_TOKEN" `
  -H "Origin: http://localhost:3000"
```

---

## Conclusion

Follow this guide step-by-step to thoroughly test the entire food delivery system. Each phase builds on the previous one, creating a complete order-to-delivery flow.

**Happy Testing! 🚀**
