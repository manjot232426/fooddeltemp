# Complete Step-by-Step Frontend-Backend Integration Guide

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Step 1: Environment Setup](#step-1-environment-setup)
3. [Step 2: API Client Configuration](#step-2-api-client-configuration)
4. [Step 3: Authentication Service](#step-3-authentication-service)
5. [Step 4: Restaurant Service](#step-4-restaurant-service)
6. [Step 5: Order Service](#step-5-order-service)
7. [Step 6: Owner Service](#step-6-owner-service)
8. [Step 7: Agent Service](#step-7-agent-service)
9. [Step 8: Admin Service](#step-8-admin-service)
10. [Step 9: WebSocket Integration](#step-9-websocket-integration)
11. [Step 10: Testing](#step-10-testing)

---

## Prerequisites

### Backend Services Running
Ensure all services are running on these ports:
- API Gateway: `http://localhost:8080`
- User Service: `http://localhost:8081`
- Restaurant Service: `http://localhost:8082`
- Order Service: `http://localhost:8083`
- Payment Service: `http://localhost:8084`
- Delivery Service: `http://localhost:8085`
- Notification Service: `http://localhost:8086`

### Test Backend
```bash
# Start all services
cd Food-Del-App
docker-compose up -d

# Verify services are running
docker-compose ps

# Test API Gateway
curl http://localhost:8080/actuator/health
```

---

## Step 1: Environment Setup

### 1.1 Install Dependencies
```bash
cd frontend
npm install axios
```

### 1.2 Create Environment Files

**File:** `frontend/.env.development`
```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_BASE_URL=ws://localhost:8080/ws
VITE_ENV=development
```

**File:** `frontend/.env.production`
```env
VITE_API_BASE_URL=https://your-production-domain.com/api
VITE_WS_BASE_URL=wss://your-production-domain.com/ws
VITE_ENV=production
```

### 1.3 Update .gitignore
```bash
# Add to frontend/.gitignore
.env.development
.env.production
.env.local
```

---

## Step 2: API Client Configuration

### 2.1 Create API Client Base
**File:** `frontend/src/app/services/apiClient.js`

```javascript
import axios from 'axios';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - Add JWT token to all requests
apiClient.interceptors.request.use(
  (config) => {
    const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
    if (user?.token) {
      config.headers.Authorization = `Bearer ${user.token}`;
    }
    
    // Log request in development
    if (import.meta.env.VITE_ENV === 'development') {
      console.log('🚀 API Request:', config.method.toUpperCase(), config.url);
    }
    
    return config;
  },
  (error) => {
    console.error('❌ Request Error:', error);
    return Promise.reject(error);
  }
);

// Response interceptor - Handle errors globally
apiClient.interceptors.response.use(
  (response) => {
    // Log response in development
    if (import.meta.env.VITE_ENV === 'development') {
      console.log('✅ API Response:', response.config.url, response.data);
    }
    return response.data;
  },
  (error) => {
    console.error('❌ Response Error:', error.response?.data || error.message);
    
    // Handle 401 Unauthorized - Token expired or invalid
    if (error.response?.status === 401) {
      localStorage.removeItem('currentUser');
      localStorage.removeItem('cart');
      window.location.href = '/login';
      return Promise.reject(new Error('Session expired. Please login again.'));
    }
    
    // Handle 403 Forbidden - Insufficient permissions
    if (error.response?.status === 403) {
      return Promise.reject(new Error('You do not have permission to perform this action.'));
    }
    
    // Handle 404 Not Found
    if (error.response?.status === 404) {
      return Promise.reject(new Error('Resource not found.'));
    }
    
    // Handle 500 Server Error
    if (error.response?.status >= 500) {
      return Promise.reject(new Error('Server error. Please try again later.'));
    }
    
    // Return error message from backend if available
    const message = error.response?.data?.message || error.message || 'An error occurred';
    return Promise.reject(new Error(message));
  }
);

export default apiClient;
```

---

## Step 3: Authentication Service

### 3.1 Create Auth Service
**File:** `frontend/src/app/services/authService.js`

```javascript
import apiClient from './apiClient';

const authService = {
  /**
   * Login user
   * POST /api/auth/login
   * @param {string} email
   * @param {string} password
   * @returns {Promise<{token, userId, name, email, role}>}
   */
  login: async (email, password) => {
    const response = await apiClient.post('/auth/login', { email, password });
    return response;
  },

  /**
   * Register new user
   * POST /api/auth/register
   * @param {string} name
   * @param {string} email
   * @param {string} password
   * @param {string} role - CUSTOMER, OWNER, AGENT, ADMIN
   * @returns {Promise<{id, name, email, role, createdAt}>}
   */
  register: async (name, email, password, role) => {
    const response = await apiClient.post('/auth/register', {
      name,
      email,
      password,
      role,
    });
    return response;
  },

  /**
   * Get current user info
   * GET /api/users/me
   * @returns {Promise<{principal, authorities}>}
   */
  getCurrentUser: async () => {
    const response = await apiClient.get('/users/me');
    return response;
  },
};

export default authService;
```

### 3.2 Update Login Page
**File:** `frontend/src/app/pages/Login.jsx`

**Find and replace:**
```javascript
// OLD
import { authAPI, sessionAPI } from '../utils/api';

// NEW
import authService from '../services/authService';
import { sessionAPI } from '../utils/api'; // Keep sessionAPI for now
```

**Update handleSubmit function:**
```javascript
const handleSubmit = async (e) => {
  e.preventDefault();
  setLoading(true);

  try {
    // Call real backend API
    const user = await authService.login(formData.email, formData.password);
    
    // Store user in localStorage
    sessionAPI.setCurrentUser(user);
    
    toast.success('Login successful!');
    
    // Redirect based on role
    if (user.role === 'CUSTOMER') {
      navigate('/restaurants');
    } else if (user.role === 'OWNER') {
      navigate('/owner/dashboard');
    } else if (user.role === 'AGENT') {
      navigate('/agent/queue');
    } else if (user.role === 'ADMIN') {
      navigate('/admin/dashboard');
    }
  } catch (error) {
    toast.error(error.message || 'Login failed');
  } finally {
    setLoading(false);
  }
};
```

**Update demo credentials section:**
```jsx
<div className="mt-6 pt-6 border-t border-gray-200">
  <p className="text-xs text-[#6B7280] text-center mb-2">Demo Credentials:</p>
  <div className="grid grid-cols-2 gap-2 text-xs">
    <div className="p-2 bg-gray-50 rounded">
      <div className="font-medium">Customer</div>
      <div>customer@fooddel.com</div>
    </div>
    <div className="p-2 bg-gray-50 rounded">
      <div className="font-medium">Owner</div>
      <div>owner@fooddel.com</div>
    </div>
    <div className="p-2 bg-gray-50 rounded">
      <div className="font-medium">Agent</div>
      <div>agent@fooddel.com</div>
    </div>
    <div className="p-2 bg-gray-50 rounded">
      <div className="font-medium">Admin</div>
      <div>admin@fooddel.com</div>
    </div>
  </div>
  <p className="text-xs text-center text-[#6B7280] mt-2">Password: admin123 / owner123 / agent123 / customer123</p>
</div>
```

### 3.3 Update Register Page
**File:** `frontend/src/app/pages/Register.jsx`

**Update imports and handleSubmit:**
```javascript
import authService from '../services/authService';

const handleSubmit = async (e) => {
  e.preventDefault();
  
  if (formData.password !== formData.confirmPassword) {
    toast.error('Passwords do not match');
    return;
  }
  
  setLoading(true);

  try {
    // Register user
    await authService.register(
      formData.name,
      formData.email,
      formData.password,
      formData.role
    );
    
    toast.success('Registration successful! Please login.');
    navigate('/login');
  } catch (error) {
    toast.error(error.message || 'Registration failed');
  } finally {
    setLoading(false);
  }
};
```

### 3.4 Test Authentication
```bash
# Start frontend
cd frontend
npm run dev

# Test login with:
# Email: customer@fooddel.com
# Password: customer123

# Check browser console for API requests
# Check localStorage for currentUser with JWT token
```

---

## Step 4: Restaurant Service

### 4.1 Create Restaurant Service
**File:** `frontend/src/app/services/restaurantService.js`
