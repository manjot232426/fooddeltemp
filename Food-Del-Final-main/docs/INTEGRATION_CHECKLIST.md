# Frontend-Backend Integration Checklist

## Quick Start Guide

### Prerequisites
- [ ] Backend services running on Docker
- [ ] Frontend dependencies installed (`npm install`)
- [ ] Environment files created

---

## Phase 1: Setup (Day 1 - 2 hours)

### Environment Configuration
- [ ] Create `frontend/.env.development`
- [ ] Create `frontend/.env.production`
- [ ] Add `.env.*` to `.gitignore`
- [ ] Install axios: `npm install axios`

### API Client
- [ ] Create `frontend/src/app/services/apiClient.js`
- [ ] Add request interceptor (JWT token)
- [ ] Add response interceptor (error handling)
- [ ] Test with simple GET request

---

## Phase 2: Authentication (Day 1 - 4 hours)

### Auth Service
- [ ] Create `frontend/src/app/services/authService.js`
- [ ] Implement `login()` method
- [ ] Implement `register()` method
- [ ] Implement `getCurrentUser()` method

### Update Pages
- [ ] Update `Login.jsx` to use `authService.login()`
- [ ] Update demo credentials (fooddel.com emails)
- [ ] Update `Register.jsx` to use `authService.register()`
- [ ] Test login with all 4 roles
- [ ] Test registration flow
- [ ] Verify JWT token in localStorage
- [ ] Verify token in API requests (check Network tab)

---

## Phase 3: Customer Features (Day 2-3 - 8 hours)

### Restaurant Service
- [ ] Create `frontend/src/app/services/restaurantService.js`
- [ ] Implement `getAll()` - GET /api/restaurants
- [ ] Implement `getById()` - GET /api/restaurants/:id
- [ ] Implement `getMenu()` - GET /api/restaurants/:restaurantId/menu

### Update Restaurant Pages
- [ ] Update `RestaurantList.jsx`
  - [ ] Replace mock API with `restaurantService.getAll()`
  - [ ] Add loading state
  - [ ] Add error handling
  - [ ] Map `status` to `isOpen` (status === 'OPEN')
  - [ ] Test filtering
  - [ ] Test sorting

- [ ] Update `RestaurantDetail.jsx`
  - [ ] Fetch restaurant details
  - [ ] Fetch menu items
  - [ ] Handle menu item availability
  - [ ] Test add to cart

### Order Service
- [ ] Create `frontend/src/app/services/orderService.js`
- [ ] Implement `create()` - POST /api/orders
- [ ] Implement `getById()` - GET /api/orders/:id
- [ ] Implement `getByCustomer()` - GET /api/orders/customer/:customerId
- [ ] Implement `updateStatus()` - PUT /api/orders/:id/status

### Update Order Pages
- [ ] Update `Checkout.jsx`
  - [ ] Replace mock order creation
  - [ ] Handle order creation errors
  - [ ] Redirect to tracking after success
  - [ ] Test complete checkout flow

- [ ] Update `OrderHistory.jsx`
  - [ ] Fetch customer orders
  - [ ] Add pagination (if needed)
  - [ ] Test order list display

### Tracking Service
- [ ] Create `frontend/src/app/services/trackingService.js`
- [ ] Implement `getOrderTracking()` - GET /api/tracking/order/:orderId
- [ ] Implement `getActiveOrders()` - GET /api/tracking/customer/:customerId/active
- [ ] Implement `getOrderTimeline()` - GET /api/tracking/order/:orderId/timeline

### Update Tracking Page
- [ ] Update `OrderTracking.jsx`
  - [ ] Fetch order tracking data
  - [ ] Display order timeline
  - [ ] Show delivery agent info
  - [ ] Test tracking display

---

## Phase 4: Owner Features (Day 3-4 - 6 hours)

### Owner Service
- [ ] Create `frontend/src/app/services/ownerService.js`
- [ ] Implement `getDashboard()` - GET /api/owner/dashboard
- [ ] Implement `getRestaurants()` - GET /api/owner/restaurants
- [ ] Implement `getRestaurantStats()` - GET /api/owner/restaurants/:id/stats
- [ ] Implement `createRestaurant()` - POST /api/restaurants
- [ ] Implement `updateRestaurant()` - PUT /api/restaurants/:id
- [ ] Implement `deleteRestaurant()` - DELETE /api/restaurants/:id
- [ ] Implement `updateRestaurantStatus()` - PATCH /api/restaurants/:id/status
- [ ] Implement `addMenuItem()` - POST /api/restaurants/:restaurantId/menu
- [ ] Implement `updateMenuItem()` - PUT /api/menu/:menuId
- [ ] Implement `deleteMenuItem()` - DELETE /api/menu/:menuId
- [ ] Implement `updateMenuItemStatus()` - PATCH /api/menu/:menuId/status

### Update Owner Pages
- [ ] Update `OwnerDashboard.jsx`
  - [ ] Fetch dashboard data
  - [ ] Display metrics
  - [ ] Show recent orders
  - [ ] Test dashboard display

- [ ] Update `OwnerRestaurants.jsx`
  - [ ] Fetch owner restaurants
  - [ ] Implement create restaurant
  - [ ] Implement update restaurant
  - [ ] Implement delete restaurant
  - [ ] Implement status toggle
  - [ ] Test CRUD operations

- [ ] Update `OwnerMenu.jsx`
  - [ ] Fetch menu items
  - [ ] Implement add menu item
  - [ ] Implement update menu item
  - [ ] Implement delete menu item
  - [ ] Implement availability toggle
  - [ ] Test menu management

- [ ] Update `OwnerOrders.jsx`
  - [ ] Fetch restaurant orders
  - [ ] Implement status update
  - [ ] Add status filters
  - [ ] Test order management

- [ ] Update `OwnerAnalytics.jsx`
  - [ ] Fetch restaurant stats
  - [ ] Display charts
  - [ ] Test analytics display

---

## Phase 5: Agent Features (Day 4-5 - 6 hours)

### Agent Service
- [ ] Create `frontend/src/app/services/agentService.js`
- [ ] Implement `getActiveDeliveries()` - GET /api/agents/:agentId/deliveries/active
- [ ] Implement `getDeliveryHistory()` - GET /api/agents/:agentId/deliveries/history
- [ ] Implement `acceptDelivery()` - POST /api/agents/:agentId/deliveries/:deliveryId/accept
- [ ] Implement `pickupOrder()` - POST /api/agents/:agentId/deliveries/:deliveryId/pickup
- [ ] Implement `completeDelivery()` - POST /api/agents/:agentId/deliveries/:deliveryId/complete
- [ ] Implement `toggleStatus()` - PUT /api/agents/:agentId/status
- [ ] Implement `getEarnings()` - GET /api/agents/:agentId/earnings

### Update Agent Pages
- [ ] Update `AgentQueue.jsx`
  - [ ] Fetch available deliveries
  - [ ] Implement accept delivery
  - [ ] Implement status toggle
  - [ ] Test delivery queue

- [ ] Update `AgentActive.jsx`
  - [ ] Fetch active delivery
  - [ ] Implement status updates
  - [ ] Implement complete delivery
  - [ ] Test active delivery flow

- [ ] Update `AgentHistory.jsx`
  - [ ] Fetch delivery history
  - [ ] Display past deliveries
  - [ ] Test history display

- [ ] Update `AgentEarnings.jsx`
  - [ ] Fetch earnings data
  - [ ] Display earnings stats
  - [ ] Test earnings display

---

## Phase 6: Admin Features (Day 5-6 - 6 hours)

### Admin Service
- [ ] Create `frontend/src/app/services/adminService.js`
- [ ] Implement `getStats()` - GET /api/admin/stats
- [ ] Implement `getHealth()` - GET /api/admin/health
- [ ] Implement `getUsers()` - GET /api/admin/users
- [ ] Implement `searchUsers()` - GET /api/admin/users/search
- [ ] Implement `updateUserRole()` - PUT /api/admin/users/:id/role
- [ ] Implement `deleteUser()` - DELETE /api/admin/users/:id
- [ ] Implement `getCampaigns()` - GET /api/campaigns
- [ ] Implement `createCampaign()` - POST /api/campaigns
- [ ] Implement `sendCampaign()` - POST /api/campaigns/:id/send
- [ ] Implement `getCampaignAnalytics()` - GET /api/campaigns/:id/analytics
- [ ] Implement `deleteCampaign()` - DELETE /api/campaigns/:id
- [ ] Implement `getTemplates()` - GET /api/templates
- [ ] Implement `createTemplate()` - POST /api/templates
- [ ] Implement `updateTemplate()` - PUT /api/templates/:id
- [ ] Implement `deleteTemplate()` - DELETE /api/templates/:id

### Update Admin Pages
- [ ] Update `AdminDashboard.jsx`
  - [ ] Fetch system stats
  - [ ] Fetch service health
  - [ ] Display metrics
  - [ ] Test dashboard

- [ ] Update `AdminUsers.jsx`
  - [ ] Fetch users (paginated)
  - [ ] Implement search
  - [ ] Implement role update
  - [ ] Implement delete user
  - [ ] Test user management

- [ ] Update `AdminRestaurants.jsx`
  - [ ] Fetch all restaurants
  - [ ] Display restaurant list
  - [ ] Test restaurant view

- [ ] Update `AdminOrders.jsx`
  - [ ] Fetch all orders
  - [ ] Display order list
  - [ ] Test order view

- [ ] Update `AdminCampaigns.jsx`
  - [ ] Fetch campaigns
  - [ ] Implement create campaign
  - [ ] Implement send campaign
  - [ ] Implement view analytics
  - [ ] Implement delete campaign
  - [ ] Test campaign management

- [ ] Update `AdminTemplates.jsx`
  - [ ] Fetch templates
  - [ ] Implement create template
  - [ ] Implement update template
  - [ ] Implement delete template
  - [ ] Test template management

---

## Phase 7: Payment Integration (Day 6 - 2 hours)

### Payment Service
- [ ] Create `frontend/src/app/services/paymentService.js`
- [ ] Implement `getPaymentOptions()` - GET /api/payments/options
- [ ] Implement `createPayment()` - POST /api/payments
- [ ] Implement `getPayment()` - GET /api/payments/:paymentId
- [ ] Implement `getPaymentsByOrder()` - GET /api/payments/order/:orderId

### Update Checkout
- [ ] Fetch payment options
- [ ] Create payment record
- [ ] Handle payment status
- [ ] Test payment flow

---

## Phase 8: Cleanup (Day 7 - 2 hours)

### Remove Mock Data
- [ ] Delete `frontend/src/app/utils/mockData.js`
- [ ] Delete `frontend/src/app/utils/api.js`
- [ ] Remove all mock API imports
- [ ] Remove localStorage-based cart (if using backend cart)

### Code Cleanup
- [ ] Remove unused imports
- [ ] Remove console.logs
- [ ] Format code
- [ ] Update comments

---

## Phase 9: Error Handling & UX (Day 7-8 - 4 hours)

### Global Error Handler
- [ ] Create `frontend/src/app/utils/errorHandler.js`
- [ ] Parse backend error responses
- [ ] Show user-friendly messages
- [ ] Handle network errors

### Loading States
- [ ] Add loading spinners to all API calls
- [ ] Implement skeleton loaders for lists
- [ ] Show progress indicators
- [ ] Disable buttons during API calls

### Toast Notifications
- [ ] Success messages for CRUD operations
- [ ] Error messages for failures
- [ ] Info messages for status changes
- [ ] Warning messages for validations

---

## Phase 10: Testing (Day 8-10 - 8 hours)

### Authentication Testing
- [ ] Test login with all 4 roles
- [ ] Test registration
- [ ] Test JWT token storage
- [ ] Test token expiration (401 redirect)
- [ ] Test logout

### Customer Flow Testing
- [ ] Browse restaurants
- [ ] Filter restaurants
- [ ] View restaurant details
- [ ] Add items to cart
- [ ] Checkout
- [ ] Track order
- [ ] View order history

### Owner Flow Testing
- [ ] View dashboard
- [ ] Create restaurant
- [ ] Update restaurant
- [ ] Delete restaurant
- [ ] Add menu item
- [ ] Update menu item
- [ ] Delete menu item
- [ ] Update order status
- [ ] View analytics

### Agent Flow Testing
- [ ] Toggle status
- [ ] View available deliveries
- [ ] Accept delivery
- [ ] Update delivery status
- [ ] Complete delivery
- [ ] View history
- [ ] View earnings

### Admin Flow Testing
- [ ] View system stats
- [ ] View service health
- [ ] Search users
- [ ] Update user role
- [ ] Delete user
- [ ] Create campaign
- [ ] Send campaign
- [ ] View analytics
- [ ] Create template
- [ ] Update template
- [ ] Delete template

### Error Scenario Testing
- [ ] Test with invalid credentials
- [ ] Test with expired token
- [ ] Test with insufficient permissions
- [ ] Test with network errors
- [ ] Test with server errors

### Performance Testing
- [ ] Test with slow network
- [ ] Test with large data sets
- [ ] Check for memory leaks
- [ ] Optimize bundle size

---

## Deployment Checklist

### Pre-deployment
- [ ] All tests passing
- [ ] No console errors
- [ ] No console warnings
- [ ] Environment variables configured
- [ ] Build succeeds (`npm run build`)

### Backend Configuration
- [ ] CORS configured for frontend domain
- [ ] SSL certificates installed (production)
- [ ] Database migrations run
- [ ] Seed data loaded

### Frontend Deployment
- [ ] Build frontend (`npm run build`)
- [ ] Deploy to hosting (Vercel/Netlify/etc)
- [ ] Configure environment variables
- [ ] Test production build
- [ ] Verify API connectivity

### Post-deployment
- [ ] Test all features in production
- [ ] Monitor error logs
- [ ] Check performance metrics
- [ ] Verify SSL/HTTPS
- [ ] Test on different devices/browsers

---

## Troubleshooting

### CORS Errors
**Problem:** Browser blocks API requests
**Solution:** Configure CORS in API Gateway
```yaml
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "http://localhost:5173"
            allowed-methods: [GET, POST, PUT, DELETE, PATCH, OPTIONS]
            allowed-headers: "*"
            allow-credentials: true
```

### 401 Unauthorized
**Problem:** API returns 401 even with token
**Solution:** 
- Check token format in Authorization header
- Verify token hasn't expired
- Check JWT secret matches between services

### Network Errors
**Problem:** API requests fail with network error
**Solution:**
- Verify backend services are running
- Check API Gateway is accessible
- Verify correct base URL in .env

### Data Not Displaying
**Problem:** API returns data but UI shows empty
**Solution:**
- Check field name mapping (backend vs frontend)
- Verify data structure matches expectations
- Check for null/undefined values
- Add console.logs to debug

---

## Progress Tracking

### Overall Progress
- [ ] Phase 1: Setup (2 hours)
- [ ] Phase 2: Authentication (4 hours)
- [ ] Phase 3: Customer Features (8 hours)
- [ ] Phase 4: Owner Features (6 hours)
- [ ] Phase 5: Agent Features (6 hours)
- [ ] Phase 6: Admin Features (6 hours)
- [ ] Phase 7: Payment Integration (2 hours)
- [ ] Phase 8: Cleanup (2 hours)
- [ ] Phase 9: Error Handling & UX (4 hours)
- [ ] Phase 10: Testing (8 hours)

**Total Estimated Time: 48 hours (6 working days)**

---

## Success Criteria

✅ **Authentication**
- Users can login with all 4 roles
- JWT tokens are stored and sent correctly
- Token expiration handled properly

✅ **Customer Features**
- Can browse and filter restaurants
- Can view restaurant details and menu
- Can add items to cart and checkout
- Can track orders in real-time
- Can view order history

✅ **Owner Features**
- Can view dashboard with real metrics
- Can manage restaurants (CRUD)
- Can manage menu items (CRUD)
- Can update order status
- Can view analytics

✅ **Agent Features**
- Can toggle availability status
- Can view and accept deliveries
- Can update delivery status
- Can complete deliveries
- Can view earnings

✅ **Admin Features**
- Can view system statistics
- Can manage users
- Can view all restaurants and orders
- Can create and manage campaigns
- Can create and manage templates

✅ **Quality**
- No console errors
- Proper error handling
- Loading states implemented
- Responsive design maintained
- All tests passing

---

## Next Steps After Integration

1. **Performance Optimization**
   - Implement request caching
   - Add lazy loading for images
   - Code splitting for routes
   - Optimize bundle size

2. **Real-time Features**
   - WebSocket for order updates
   - WebSocket for delivery tracking
   - Live notifications

3. **Advanced Features**
   - Search with autocomplete
   - Advanced filtering
   - Map integration
   - Push notifications

4. **Analytics**
   - User behavior tracking
   - Error tracking
   - Performance monitoring

5. **Documentation**
   - API documentation
   - User guides
   - Developer documentation

---

**Remember:** Test each phase thoroughly before moving to the next. Document any issues or blockers immediately.
