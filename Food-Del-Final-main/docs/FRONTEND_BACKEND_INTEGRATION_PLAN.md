# Frontend-Backend Integration Plan

## Executive Summary

The frontend is a **React + Vite** application using **JSX** (not TypeScript) with **Tailwind CSS**, **Radix UI**, **Material-UI**, and **React Router v7**. It currently uses **mock data** and **localStorage** for all operations. This plan outlines the step-by-step integration with the Spring Boot microservices backend.

---

## Current Frontend Architecture

### Tech Stack
- **Framework**: React 18.3.1
- **Build Tool**: Vite 6.3.5
- **Routing**: React Router 7.13.0
- **UI Libraries**: 
  - Radix UI (headless components)
  - Material-UI (@mui/material 7.3.5)
  - Lucide React (icons)
- **Styling**: Tailwind CSS 4.1.12
- **Forms**: React Hook Form 7.55.0
- **Notifications**: Sonner 2.0.3
- **Language**: **JavaScript (JSX)** - No TypeScript

### Current State
✅ **Fully Implemented UI** for all 4 roles (Customer, Owner, Agent, Admin)
✅ **Complete routing** with protected routes
✅ **Mock API layer** (`utils/api.js`)
✅ **Mock data** (`utils/mockData.js`)
✅ **LocalStorage-based** authentication and cart
❌ **No real backend integration**

---

## Backend API Structure

### Base URL
```
http://localhost:8080/api
```

### Services & Ports
- API Gateway: 8080
- User Service: 8081
- Restaurant Service: 8082
- Order Service: 8083
- Payment Service: 8084
- Delivery Service: 8085
- Notification Service: 8086

---

## Integration Plan - Phase by Phase

## **PHASE 1: Setup & Configuration** (Day 1)

### 1.1 Environment Configuration
**Files to Create:**
- `frontend/.env.development`
- `frontend/.env.production`

**Content:**
```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_BASE_URL=ws://localhost:8080/ws
```

### 1.2 Install Additional Dependencies
```bash
cd frontend
npm install axios
npm install socket.io-client  # For WebSocket real-time updates
```

### 1.3 Create API Client Service
**File:** `frontend/src/app/services/apiClient.js`

**Features:**
- Axios instance with base URL
- Request interceptor (add JWT token)
- Response interceptor (handle 401, refresh token)
- Error handling and transformation
- Request/response logging (dev mode)

**Structure:**
```javascript
import axios from 'axios';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Request interceptor - add JWT token
apiClient.interceptors.request.use(
  (config) => {
    const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
    if (user?.token) {
      config.headers.Authorization = `Bearer ${user.token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor - handle errors
apiClient.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      // Clear session and redirect to login
      localStorage.removeItem('currentUser');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

---

## **PHASE 2: Authentication Integration** (Day 1-2)

### 2.1 Update Auth API
**File:** `frontend/src/app/services/authService.js`

**Endpoints to Integrate:**
```javascript
// POST /api/auth/login
login(email, password) {
  return apiClient.post('/auth/login', { email, password });
  // Response: { token, userId, name, email, role }
}

// POST /api/auth/register
register(name, email, password, role) {
  return apiClient.post('/auth/register', { name, email, password, role });
  // Response: { id, name, email, role, createdAt }
}

// GET /api/users/me
getCurrentUser() {
  return apiClient.get('/users/me');
  // Response: { principal, authorities }
}
```

### 2.2 Update Login Page
**File:** `frontend/src/app/pages/Login.jsx`

**Changes:**
- Replace `authAPI.login()` with `authService.login()`
- Store JWT token in localStorage
- Handle backend error responses
- Update demo credentials to match backend DataSeeder

**Backend Test Users:**
```
admin@fooddel.com / admin123
owner@fooddel.com / owner123
agent@fooddel.com / agent123
customer@fooddel.com / customer123
```

### 2.3 Update Register Page
**File:** `frontend/src/app/pages/Register.jsx`

**Changes:**
- Replace `authAPI.register()` with `authService.register()`
- Handle validation errors from backend
- Auto-login after successful registration

### 2.4 Update Protected Route
**File:** `frontend/src/app/routes.jsx`

**Changes:**
- Verify JWT token validity
- Check user role for role-based routes
- Redirect to appropriate dashboard based on role

---

## **PHASE 3: Customer Features Integration** (Day 2-3)

### 3.1 Restaurant Service
**File:** `frontend/src/app/services/restaurantService.js`

**Endpoints:**
```javascript
// GET /api/restaurants
getAll(filters) {
  return apiClient.get('/restaurants', { params: filters });
}

// GET /api/restaurants/:id
getById(id) {
  return apiClient.get(`/restaurants/${id}`);
}

// GET /api/restaurants/:restaurantId/menu
getMenu(restaurantId) {
  return apiClient.get(`/restaurants/${restaurantId}/menu`);
}
```

### 3.2 Update Restaurant List Page
**File:** `frontend/src/app/pages/RestaurantList.jsx`

**Changes:**
- Replace mock API with `restaurantService.getAll()`
- Handle loading states
- Handle empty states
- Implement real-time filtering
- Map backend response fields:
  - `status` → `isOpen` (status === 'OPEN')
  - Add `cuisineType`, `rating`, `deliveryTime`, `deliveryFee`

### 3.3 Update Restaurant Detail Page
**File:** `frontend/src/app/pages/RestaurantDetail.jsx`

**Changes:**
- Fetch restaurant details from backend
- Fetch menu items from backend
- Handle menu item availability
- Update cart logic

### 3.4 Order Service
**File:** `frontend/src/app/services/orderService.js`

**Endpoints:**
```javascript
// POST /api/orders
create(orderData) {
  return apiClient.post('/orders', orderData);
}

// GET /api/orders/:id
getById(orderId) {
  return apiClient.get(`/orders/${orderId}`);
}

// GET /api/orders/customer/:customerId
getByCustomer(customerId) {
  return apiClient.get(`/orders/customer/${customerId}`);
}

// PUT /api/orders/:id/status
updateStatus(orderId, status) {
  return apiClient.put(`/orders/${orderId}/status`, { status });
}
```

### 3.5 Update Checkout Page
**File:** `frontend/src/app/pages/Checkout.jsx`

**Changes:**
- Replace mock order creation with `orderService.create()`
- Calculate delivery cost from backend
- Integrate payment service
- Handle order creation errors
- Redirect to order tracking after success

### 3.6 Tracking Service
**File:** `frontend/src/app/services/trackingService.js`

**Endpoints:**
```javascript
// GET /api/tracking/order/:orderId
getOrderTracking(orderId) {
  return apiClient.get(`/tracking/order/${orderId}`);
}

// GET /api/tracking/customer/:customerId/active
getActiveOrders(customerId) {
  return apiClient.get(`/tracking/customer/${customerId}/active`);
}

// GET /api/tracking/order/:orderId/timeline
getOrderTimeline(orderId) {
  return apiClient.get(`/tracking/order/${orderId}/timeline`);
}
```

### 3.7 Update Order Tracking Page
**File:** `frontend/src/app/pages/OrderTracking.jsx`

**Changes:**
- Fetch real-time order status
- Implement WebSocket for live updates
- Show delivery agent info
- Display order timeline
- Add map integration (optional)

### 3.8 Update Order History Page
**File:** `frontend/src/app/pages/OrderHistory.jsx`

**Changes:**
- Fetch customer orders from backend
- Implement pagination
- Add filters (status, date range)
- Enable reorder functionality

---

## **PHASE 4: Owner Features Integration** (Day 3-4)

### 4.1 Owner Dashboard Service
**File:** `frontend/src/app/services/ownerService.js`

**Endpoints:**
```javascript
// GET /api/owner/dashboard
getDashboard() {
  return apiClient.get('/owner/dashboard');
}

// GET /api/owner/restaurants
getRestaurants() {
  return apiClient.get('/owner/restaurants');
}

// GET /api/owner/restaurants/:id/stats
getRestaurantStats(restaurantId) {
  return apiClient.get(`/owner/restaurants/${restaurantId}/stats`);
}
```

### 4.2 Update Owner Dashboard
**File:** `frontend/src/app/pages/owner/OwnerDashboard.jsx`

**Changes:**
- Fetch dashboard data from backend
- Display real metrics (orders, revenue, ratings)
- Show recent orders
- Add revenue chart

### 4.3 Update Owner Restaurants Page
**File:** `frontend/src/app/pages/owner/OwnerRestaurants.jsx`

**Endpoints:**
```javascript
// POST /api/restaurants
createRestaurant(data) {
  return apiClient.post('/restaurants', data);
}

// PUT /api/restaurants/:id
updateRestaurant(id, data) {
  return apiClient.put(`/restaurants/${id}`, data);
}

// DELETE /api/restaurants/:id
deleteRestaurant(id) {
  return apiClient.delete(`/restaurants/${id}`);
}

// PATCH /api/restaurants/:id/status
updateStatus(id, active) {
  return apiClient.patch(`/restaurants/${id}/status`, { active });
}
```

### 4.4 Update Owner Menu Page
**File:** `frontend/src/app/pages/owner/OwnerMenu.jsx`

**Endpoints:**
```javascript
// POST /api/restaurants/:restaurantId/menu
addMenuItem(restaurantId, data) {
  return apiClient.post(`/restaurants/${restaurantId}/menu`, data);
}

// PUT /api/menu/:menuId
updateMenuItem(menuId, data) {
  return apiClient.put(`/menu/${menuId}`, data);
}

// DELETE /api/menu/:menuId
deleteMenuItem(menuId) {
  return apiClient.delete(`/menu/${menuId}`);
}

// PATCH /api/menu/:menuId/status
updateMenuItemStatus(menuId, available) {
  return apiClient.patch(`/menu/${menuId}/status`, { available });
}
```

### 4.5 Update Owner Orders Page
**File:** `frontend/src/app/pages/owner/OwnerOrders.jsx`

**Changes:**
- Fetch restaurant orders
- Implement real-time updates (WebSocket)
- Update order status (CONFIRMED, PREPARING, READY)
- Add auto-refresh every 30 seconds
- Filter by status

---

## **PHASE 5: Agent Features Integration** (Day 4-5)

### 5.1 Agent Service
**File:** `frontend/src/app/services/agentService.js`

**Endpoints:**
```javascript
// GET /api/agents/:agentId/deliveries/active
getActiveDeliveries(agentId) {
  return apiClient.get(`/agents/${agentId}/deliveries/active`);
}

// GET /api/agents/:agentId/deliveries/history
getDeliveryHistory(agentId, limit = 20) {
  return apiClient.get(`/agents/${agentId}/deliveries/history`, { params: { limit } });
}

// POST /api/agents/:agentId/deliveries/:deliveryId/accept
acceptDelivery(agentId, deliveryId) {
  return apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/accept`);
}

// POST /api/agents/:agentId/deliveries/:deliveryId/pickup
pickupOrder(agentId, deliveryId) {
  return apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/pickup`);
}

// POST /api/agents/:agentId/deliveries/:deliveryId/complete
completeDelivery(agentId, deliveryId, notes) {
  return apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/complete`, { notes });
}

// PUT /api/agents/:agentId/status
toggleStatus(agentId, status) {
  return apiClient.put(`/agents/${agentId}/status`, null, { params: { status } });
}

// GET /api/agents/:agentId/earnings
getEarnings(agentId) {
  return apiClient.get(`/agents/${agentId}/earnings`);
}
```

### 5.2 Update Agent Pages
**Files:**
- `frontend/src/app/pages/agent/AgentQueue.jsx`
- `frontend/src/app/pages/agent/AgentActive.jsx`
- `frontend/src/app/pages/agent/AgentHistory.jsx`
- `frontend/src/app/pages/agent/AgentEarnings.jsx`

**Changes:**
- Replace all mock data with real API calls
- Implement status toggle (Available/Offline)
- Add real-time delivery updates
- Show actual earnings and statistics

---

## **PHASE 6: Admin Features Integration** (Day 5-6)

### 6.1 Admin Service
**File:** `frontend/src/app/services/adminService.js`

**Endpoints:**
```javascript
// System Stats
getStats() {
  return apiClient.get('/admin/stats');
}

// Service Health
getHealth() {
  return apiClient.get('/admin/health');
}

// User Management
getUsers(page = 0, size = 20) {
  return apiClient.get('/admin/users', { params: { page, size } });
}

searchUsers(query, role) {
  return apiClient.get('/admin/users/search', { params: { query, role } });
}

updateUserRole(userId, role) {
  return apiClient.put(`/admin/users/${userId}/role`, { role });
}

deleteUser(userId) {
  return apiClient.delete(`/admin/users/${userId}`);
}

// Campaign Management
getCampaigns() {
  return apiClient.get('/campaigns');
}

createCampaign(data) {
  return apiClient.post('/campaigns', data);
}

sendCampaign(campaignId) {
  return apiClient.post(`/campaigns/${campaignId}/send`);
}

getCampaignAnalytics(campaignId) {
  return apiClient.get(`/campaigns/${campaignId}/analytics`);
}

deleteCampaign(campaignId) {
  return apiClient.delete(`/campaigns/${campaignId}`);
}

// Template Management
getTemplates() {
  return apiClient.get('/templates');
}

createTemplate(data) {
  return apiClient.post('/templates', data);
}

updateTemplate(templateId, data) {
  return apiClient.put(`/templates/${templateId}`, data);
}

deleteTemplate(templateId) {
  return apiClient.delete(`/templates/${templateId}`);
}
```

### 6.2 Update Admin Pages
**Files:**
- `frontend/src/app/pages/admin/AdminDashboard.jsx`
- `frontend/src/app/pages/admin/AdminUsers.jsx`
- `frontend/src/app/pages/admin/AdminRestaurants.jsx`
- `frontend/src/app/pages/admin/AdminOrders.jsx`
- `frontend/src/app/pages/admin/AdminCampaigns.jsx`
- `frontend/src/app/pages/admin/AdminTemplates.jsx`

**Changes:**
- Replace all mock data with real API calls
- Implement pagination for user list
- Add search functionality
- Enable CRUD operations
- Show real system statistics

---

## **PHASE 7: Real-time Features** (Day 6-7)

### 7.1 WebSocket Integration
**File:** `frontend/src/app/services/websocketService.js`

**Features:**
- Connect to WebSocket server
- Subscribe to order status updates
- Subscribe to delivery location updates
- Handle reconnection
- Emit events

**Topics:**
```javascript
// Order status updates
/topic/orders/{orderId}/status

// Delivery location updates
/topic/deliveries/{deliveryId}/location

// New order notifications (for owners)
/topic/restaurants/{restaurantId}/orders

// New delivery assignments (for agents)
/topic/agents/{agentId}/deliveries
```

### 7.2 Implement Real-time Updates
**Pages to Update:**
- Order Tracking (customer)
- Owner Orders (real-time new orders)
- Agent Queue (real-time delivery assignments)
- Agent Active (delivery location updates)

---

## **PHASE 8: Payment Integration** (Day 7)

### 8.1 Payment Service
**File:** `frontend/src/app/services/paymentService.js`

**Endpoints:**
```javascript
// GET /api/payments/options
getPaymentOptions() {
  return apiClient.get('/payments/options');
}

// POST /api/payments
createPayment(paymentData) {
  return apiClient.post('/payments', paymentData);
}

// GET /api/payments/:paymentId
getPayment(paymentId) {
  return apiClient.get(`/payments/${paymentId}`);
}

// GET /api/payments/order/:orderId
getPaymentsByOrder(orderId) {
  return apiClient.get(`/payments/order/${orderId}`);
}
```

### 8.2 Update Checkout Flow
- Fetch payment options from backend
- Create payment record
- Handle payment status
- Link payment to order

---

## **PHASE 9: Error Handling & Loading States** (Day 8)

### 9.1 Global Error Handler
**File:** `frontend/src/app/utils/errorHandler.js`

**Features:**
- Parse backend error responses
- Show user-friendly error messages
- Log errors to console (dev mode)
- Handle network errors
- Handle 401/403 errors

### 9.2 Loading States
**Components to Update:**
- Add loading spinners to all API calls
- Implement skeleton loaders for lists
- Show progress indicators for long operations
- Disable buttons during API calls

### 9.3 Toast Notifications
- Success messages for CRUD operations
- Error messages for failures
- Info messages for status changes
- Warning messages for validations

---

## **PHASE 10: Testing & Optimization** (Day 9-10)

### 10.1 Integration Testing
- Test all authentication flows
- Test all CRUD operations
- Test real-time updates
- Test error scenarios
- Test role-based access

### 10.2 Performance Optimization
- Implement request caching
- Add debouncing for search
- Lazy load images
- Code splitting for routes
- Optimize bundle size

### 10.3 CORS Configuration
**Backend:** Ensure all services allow frontend origin
```yaml
# In each service's application.yml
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

---

## File Structure After Integration

```
frontend/
├── src/
│   ├── app/
│   │   ├── components/        # UI components (no changes)
│   │   ├── pages/             # Update all pages
│   │   ├── services/          # NEW - API services
│   │   │   ├── apiClient.js
│   │   │   ├── authService.js
│   │   │   ├── restaurantService.js
│   │   │   ├── orderService.js
│   │   │   ├── trackingService.js
│   │   │   ├── paymentService.js
│   │   │   ├── agentService.js
│   │   │   ├── ownerService.js
│   │   │   ├── adminService.js
│   │   │   └── websocketService.js
│   │   ├── utils/
│   │   │   ├── api.js         # REMOVE - replaced by services
│   │   │   ├── mockData.js    # REMOVE - no longer needed
│   │   │   └── errorHandler.js # NEW
│   │   ├── App.jsx
│   │   └── routes.jsx         # Update ProtectedRoute
│   └── styles/                # No changes
├── .env.development           # NEW
├── .env.production            # NEW
└── package.json               # Add axios, socket.io-client
```

---

## API Response Mapping

### Backend → Frontend Field Mapping

**Restaurant:**
```javascript
Backend: { id, name, description, address, phone, ownerId, active, cuisineType, rating, deliveryTime, deliveryFee, status, createdAt, updatedAt }
Frontend: Same + add computed field: isOpen = (status === 'OPEN')
```

**Order:**
```javascript
Backend: { id, customerId, restaurantId, status, items, deliveryAddress, totalAmount, createdAt, updatedAt }
Frontend: Same
```

**User:**
```javascript
Backend: { id, name, email, role, createdAt }
Frontend: Same + token (from login response)
```

---

## Testing Checklist

### Authentication
- [ ] Login with all 4 roles
- [ ] Register new user
- [ ] JWT token stored correctly
- [ ] Token sent in requests
- [ ] 401 redirects to login
- [ ] Logout clears session

### Customer Flow
- [ ] Browse restaurants
- [ ] Filter restaurants
- [ ] View restaurant details
- [ ] Add items to cart
- [ ] Checkout and create order
- [ ] Track order status
- [ ] View order history

### Owner Flow
- [ ] View dashboard
- [ ] Manage restaurants
- [ ] Manage menu items
- [ ] View and update orders
- [ ] View analytics

### Agent Flow
- [ ] Toggle status
- [ ] View available deliveries
- [ ] Accept delivery
- [ ] Update delivery status
- [ ] Complete delivery
- [ ] View earnings

### Admin Flow
- [ ] View system stats
- [ ] Manage users
- [ ] Update user roles
- [ ] Delete users
- [ ] Manage campaigns
- [ ] Manage templates

---

## Environment Variables

### Development
```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_BASE_URL=ws://localhost:8080/ws
VITE_ENV=development
```

### Production
```env
VITE_API_BASE_URL=https://api.foodexpress.com/api
VITE_WS_BASE_URL=wss://api.foodexpress.com/ws
VITE_ENV=production
```

---

## Migration Strategy

### Step 1: Parallel Development
- Keep mock API alongside real API
- Add feature flag to switch between mock/real
- Test each feature individually

### Step 2: Gradual Migration
- Migrate authentication first
- Then customer features
- Then owner features
- Then agent features
- Finally admin features

### Step 3: Remove Mock Data
- Once all features tested, remove mock files
- Remove localStorage-based logic
- Clean up unused code

---

## Potential Issues & Solutions

### Issue 1: CORS Errors
**Solution:** Configure CORS in API Gateway to allow frontend origin

### Issue 2: JWT Token Expiration
**Solution:** Implement token refresh logic in axios interceptor

### Issue 3: WebSocket Connection Failures
**Solution:** Implement reconnection logic with exponential backoff

### Issue 4: Different Field Names
**Solution:** Create mapper functions to transform backend responses

### Issue 5: Missing Backend Endpoints
**Solution:** Document and request backend team to implement

---

## Timeline Summary

| Phase | Duration | Description |
|-------|----------|-------------|
| Phase 1 | 1 day | Setup & Configuration |
| Phase 2 | 1 day | Authentication Integration |
| Phase 3 | 2 days | Customer Features |
| Phase 4 | 1 day | Owner Features |
| Phase 5 | 1 day | Agent Features |
| Phase 6 | 1 day | Admin Features |
| Phase 7 | 1 day | Real-time Features |
| Phase 8 | 1 day | Payment Integration |
| Phase 9 | 1 day | Error Handling |
| Phase 10 | 1 day | Testing & Optimization |
| **Total** | **10 days** | Complete Integration |

---

## Success Criteria

✅ All pages fetch data from backend APIs
✅ Authentication works with JWT tokens
✅ Role-based access control implemented
✅ Real-time updates working (WebSocket)
✅ Error handling implemented
✅ Loading states implemented
✅ All CRUD operations working
✅ Payment flow integrated
✅ No mock data remaining
✅ All tests passing

---

## Next Steps

1. Review this plan with the team
2. Set up development environment
3. Start with Phase 1 (Setup & Configuration)
4. Implement phase by phase
5. Test each phase before moving to next
6. Document any issues or blockers
7. Deploy to staging for QA testing
8. Deploy to production

---

**Note:** This is a comprehensive plan. Actual implementation may vary based on team size, priorities, and any backend API changes discovered during integration.
