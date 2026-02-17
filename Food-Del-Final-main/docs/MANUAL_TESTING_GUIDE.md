# Manual Testing Guide - Food Delivery Platform

## 🚀 System Status

### Backend Services (Docker)
All services are running on Docker:
- ✅ **API Gateway**: http://localhost:8080
- ✅ **Eureka Server**: http://localhost:8761
- ✅ **User Service**: Port 8081
- ✅ **Restaurant Service**: Port 8082
- ✅ **Order Service**: Port 8083
- ✅ **Payment Service**: Port 8084
- ✅ **Delivery Service**: Port 8085
- ✅ **Notification Service**: Port 8086
- ✅ **MySQL Database**: Port 3307
- ✅ **Kafka**: Port 9092
- ✅ **Zookeeper**: Port 2181

### Frontend Application
- ✅ **React App**: http://localhost:3000

---

## 📋 Test Credentials

### Admin User
- **Email**: admin@fooddelivery.com
- **Password**: admin123
- **Role**: ADMIN

### Restaurant Owner
- **Email**: owner@restaurant.com
- **Password**: owner123
- **Role**: RESTAURANT_OWNER

### Delivery Agent
- **Email**: agent@delivery.com
- **Password**: agent123
- **Role**: DELIVERY_AGENT

### Customer
- **Email**: customer@example.com
- **Password**: customer123
- **Role**: CUSTOMER

---

## 🧪 Testing Scenarios

### 1. User Registration & Authentication

#### Test New User Registration
1. Navigate to http://localhost:3000
2. Click "Register" or "Sign Up"
3. Fill in the registration form:
   - Name: Test User
   - Email: testuser@example.com
   - Password: Test123!
   - Role: CUSTOMER
4. Click "Register"
5. **Expected**: Automatically logged in and redirected to customer dashboard

#### Test Login
1. Navigate to http://localhost:3000/login
2. Enter credentials (use any test account above)
3. Click "Login"
4. **Expected**: Redirected to role-specific dashboard

#### Test Token Refresh
1. Login and wait for token to expire (or manually clear token)
2. Make an API request
3. **Expected**: Token automatically refreshes, request succeeds

---

### 2. Customer Workflow

#### Browse Restaurants
1. Login as Customer
2. Navigate to "Browse Restaurants"
3. **Test Features**:
   - Search by restaurant name or cuisine
   - Filter by cuisine type (Italian, Japanese, etc.)
   - Filter by minimum rating
   - Filter by price range
   - Sort by rating, delivery time, or distance
   - Scroll down to test infinite scroll
4. **Expected**: Restaurants display with correct filters and sorting

#### View Restaurant Details
1. Click on any restaurant card
2. **Expected**: 
   - Restaurant details displayed
   - Menu items organized by category
   - Add to cart functionality available

#### Place an Order
1. From restaurant detail page, add items to cart
2. Click "View Cart" or cart icon
3. Review cart items
4. Click "Checkout"
5. Enter delivery address
6. Select payment method
7. Click "Place Order"
8. **Expected**: 
   - Order created successfully
   - Redirected to order tracking page
   - Real-time status updates via WebSocket

#### Track Order
1. After placing order, view order tracking page
2. **Expected**:
   - Order status displayed (PENDING → CONFIRMED → PREPARING → READY → PICKED_UP → IN_DELIVERY → DELIVERED)
   - Real-time updates when status changes
   - Delivery agent location on map (when assigned)
   - Estimated delivery time

---

### 3. Restaurant Owner Workflow

#### View Dashboard
1. Login as Restaurant Owner
2. **Expected**:
   - Today's revenue displayed
   - Pending orders count
   - Order trends chart
   - Quick access to manage menu and orders

#### Manage Restaurants
1. Navigate to "My Restaurants"
2. **Expected**: List of owner's restaurants
3. Click "Add Restaurant" (if available)
4. Fill in restaurant details
5. **Expected**: New restaurant created

#### Manage Menu Items
1. Navigate to "Menu Management"
2. **Test Features**:
   - View all menu items by category
   - Add new menu item (with image upload)
   - Edit existing menu item
   - Toggle item availability
   - Delete menu item
   - Batch operations (select multiple items, mark available/unavailable)
3. **Expected**: All CRUD operations work correctly

#### Manage Orders
1. Navigate to "Orders"
2. View list of restaurant orders
3. **Test Status Updates**:
   - Mark order as "Preparing"
   - Mark order as "Ready for Pickup"
4. **Expected**: 
   - Status updates immediately
   - Customer receives real-time notification
   - Optimistic UI update with rollback on error

---

### 4. Delivery Agent Workflow

#### View Dashboard
1. Login as Delivery Agent
2. **Expected**:
   - Available deliveries displayed
   - Current schedule shown
   - Today's earnings

#### Accept Delivery
1. View available deliveries
2. Click "Accept" on a delivery
3. **Expected**:
   - Delivery assigned to agent
   - Removed from available list
   - Added to active deliveries

#### Manage Active Delivery
1. Navigate to active delivery
2. **Test Status Updates**:
   - Mark as "Picked Up"
   - Mark as "In Transit"
   - Mark as "Delivered"
3. **Expected**: 
   - Status updates in real-time
   - Customer sees updates
   - Location tracking active

#### Location Tracking
1. While on active delivery page
2. **Expected**:
   - Browser requests location permission
   - Location sent to server every 10 seconds
   - Customer can see agent location on map

---

### 5. Admin Workflow

#### View Dashboard
1. Login as Admin
2. **Expected**:
   - System statistics (total users, orders, revenue)
   - Service health status
   - Recent activity

#### Manage Users
1. Navigate to "User Management"
2. **Test Features**:
   - View paginated user list
   - Search users by name or email
   - Update user role
   - Delete user
3. **Expected**: All operations work with proper validation

#### Manage Notifications
1. Navigate to "Notifications"
2. **Test Features**:
   - View notification templates
   - Create new template
   - Edit template
   - Create campaign
   - View campaign analytics
3. **Expected**: Templates and campaigns managed successfully

---

### 6. Real-Time Features

#### WebSocket Connection
1. Login and navigate to order tracking or active delivery
2. Open browser DevTools → Network → WS
3. **Expected**: WebSocket connection established

#### Real-Time Order Updates
1. As Customer, place an order
2. As Owner (in another browser/incognito), update order status
3. **Expected**: Customer sees status update immediately without refresh

#### Real-Time Location Tracking
1. As Customer, track an order with assigned agent
2. As Agent (in another browser), move to active delivery page
3. **Expected**: Customer sees agent location update on map

---

### 7. Error Handling

#### Network Error
1. Stop Docker containers: `docker-compose down`
2. Try to make any API request
3. **Expected**: 
   - User-friendly error message
   - Offline indicator displayed
   - Requests queued for retry

#### Validation Errors
1. Try to submit forms with invalid data
2. **Expected**:
   - Real-time field validation
   - Error messages displayed
   - Submit button disabled

#### 401 Unauthorized
1. Manually clear auth token from localStorage
2. Try to access protected route
3. **Expected**: Redirected to login page

#### 403 Forbidden
1. Login as Customer
2. Try to access `/admin` route directly
3. **Expected**: Redirected to unauthorized page

---

### 8. Caching & Performance

#### Cache Hit
1. Navigate to restaurant list
2. Navigate away
3. Navigate back to restaurant list
4. **Expected**: Data loads instantly from cache

#### Stale-While-Revalidate
1. View restaurant list (data cached)
2. Wait for stale time (5 minutes) or manually invalidate
3. Navigate back to restaurant list
4. **Expected**: 
   - Cached data shown immediately
   - Background refetch occurs
   - UI updates when fresh data arrives

#### Optimistic Updates
1. As Owner, toggle menu item availability
2. **Expected**:
   - UI updates immediately
   - If server request fails, UI rolls back
   - Error message displayed

---

### 9. Pagination & Infinite Scroll

#### Pagination (User Management)
1. Login as Admin
2. Navigate to User Management
3. **Test**:
   - Click next/previous page
   - Change page size
   - Navigate to specific page
4. **Expected**: Correct data loaded for each page

#### Infinite Scroll (Restaurant Browse)
1. Navigate to restaurant browse
2. Scroll to bottom of page
3. **Expected**:
   - Loading indicator appears
   - Next page of restaurants loads automatically
   - No duplicate items

---

### 10. Search & Filters

#### Debounced Search
1. Navigate to restaurant browse
2. Type in search box
3. **Expected**: 
   - Search triggers after 300ms of no typing
   - Results update dynamically

#### Multiple Filters
1. Apply multiple filters (cuisine + rating + price)
2. **Expected**: Results match ALL filter criteria (AND logic)

#### Clear Filters
1. Apply filters
2. Click "Clear Filters"
3. **Expected**: All filters reset, full list displayed

---

## 🐛 Common Issues & Solutions

### Frontend won't start
```bash
cd food-delivery-frontend
npm install
npm run dev
```

### Backend services not responding
```bash
docker-compose down
docker-compose up -d
# Wait 30 seconds for services to start
```

### Database connection errors
```bash
# Check MySQL is running
docker logs mysqldb

# Restart if needed
docker-compose restart mysqldb
```

### WebSocket connection fails
- Check API Gateway is running: http://localhost:8080/actuator/health
- Check browser console for WebSocket errors
- Verify CORS configuration allows WebSocket connections

### CORS errors
- Ensure API Gateway CORS configuration includes frontend URL
- Check browser console for specific CORS error
- Verify `Access-Control-Allow-Origin` header in response

---

## 📊 Monitoring

### Check Service Health
```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Eureka Dashboard
# Open http://localhost:8761 in browser

# Individual Services
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Restaurant Service
# ... etc
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker logs -f user-service
docker logs -f api-gateway
```

### Database Access
```bash
# Connect to MySQL
docker exec -it mysqldb mysql -u root -prootpassword

# Show databases
SHOW DATABASES;
USE fooddelivery;
SHOW TABLES;
```

---

## ✅ Testing Checklist

- [ ] User registration works
- [ ] Login with all 4 roles works
- [ ] Token refresh works automatically
- [ ] Customer can browse restaurants
- [ ] Customer can place order
- [ ] Customer can track order in real-time
- [ ] Owner can manage menu items
- [ ] Owner can update order status
- [ ] Agent can accept deliveries
- [ ] Agent can update delivery status
- [ ] Agent location tracking works
- [ ] Admin can manage users
- [ ] Admin can view system stats
- [ ] WebSocket real-time updates work
- [ ] Error handling displays user-friendly messages
- [ ] Offline detection works
- [ ] Form validation works
- [ ] Pagination works
- [ ] Infinite scroll works
- [ ] Search and filters work
- [ ] Optimistic updates work
- [ ] Cache strategy works

---

## 🎯 Next Steps

After manual testing:
1. Document any bugs found
2. Test on different browsers (Chrome, Firefox, Safari, Edge)
3. Test on mobile devices (responsive design)
4. Perform load testing
5. Security testing (XSS, CSRF, SQL injection)
6. Accessibility testing (screen readers, keyboard navigation)
7. Performance optimization
8. Production deployment

---

**Happy Testing! 🚀**
