# Food Delivery Platform - Backend Services

A comprehensive microservices-based food delivery platform built with Spring Boot, featuring user management, restaurant operations, order processing, delivery tracking, payment processing, and notification services.

## 🏗️ Architecture

This project follows a microservices architecture with the following services:

- **API Gateway** (Port 8080) - Entry point for all client requests
- **Eureka Server** (Port 8761) - Service discovery and registration
- **User Service** (Port 8081) - Authentication, user management, and admin operations
- **Restaurant Service** (Port 8082) - Restaurant and menu management
- **Order Service** (Port 8083) - Order creation and tracking
- **Payment Service** (Port 8084) - Payment processing
- **Delivery Service** (Port 8085) - Delivery assignment and tracking
- **Notification Service** (Port 8086) - Campaign and notification management

## 🚀 Tech Stack

- **Backend Framework**: Spring Boot 3.2.2
- **Language**: Java 17
- **Database**: MySQL 8.0
- **Message Broker**: Apache Kafka
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Authentication**: JWT (JSON Web Tokens)
- **Containerization**: Docker & Docker Compose

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.9+
- Docker & Docker Compose
- MySQL 8.0 (or use Docker)
- Git

## 🛠️ Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/food-deli-project/Food-Del-App.git
cd Food-Del-App
```

### 2. Start Infrastructure Services

```bash
docker-compose up -d mysqldb zookeeper kafka eureka-server
```

Wait for services to be healthy (about 30 seconds).

### 3. Start All Microservices

```bash
docker-compose up -d
```

### 4. Verify Services

Check if all services are running:

```bash
docker-compose ps
```

Access Eureka Dashboard: http://localhost:8761

## 🔑 API Endpoints

### Base URL
All APIs are accessible through the API Gateway: `http://localhost:8080/api`

### Authentication (Public)

```
POST /api/auth/register - Register new user
POST /api/auth/login - Login and get JWT token
```

### User Management

```
GET /api/users/me - Get current user info
```

### Admin Operations (ADMIN role required)

```
GET /api/admin/users?page=0&size=20 - Get all users (paginated)
GET /api/admin/users/{id} - Get user by ID
PUT /api/admin/users/{id}/role - Update user role
DELETE /api/admin/users/{id} - Delete user
GET /api/admin/users/search?query=john&role=CUSTOMER - Search users
GET /api/admin/stats - Get system statistics
GET /api/admin/health - Get services health status
```

### Restaurants

```
GET /api/restaurants - Get all restaurants
GET /api/restaurants/{id} - Get restaurant by ID
POST /api/restaurants - Create restaurant (OWNER role)
PUT /api/restaurants/{id} - Update restaurant (OWNER role)
DELETE /api/restaurants/{id} - Delete restaurant (OWNER role)
PATCH /api/restaurants/{id}/status - Update restaurant status
GET /api/restaurants/owner/{ownerId} - Get restaurants by owner
```

### Menu Items

```
GET /api/restaurants/{restaurantId}/menu - Get menu items
GET /api/menu/{menuId} - Get menu item by ID
POST /api/restaurants/{restaurantId}/menu - Add menu item (OWNER role)
PUT /api/menu/{menuId} - Update menu item (OWNER role)
DELETE /api/menu/{menuId} - Delete menu item (OWNER role)
PATCH /api/menu/{menuId}/status - Update menu item availability
```

### Owner Dashboard

```
GET /api/owner/restaurants - Get owner's restaurants
GET /api/owner/restaurants/{id}/stats - Get restaurant statistics
GET /api/owner/dashboard - Get owner dashboard summary
```

### Orders

```
POST /api/orders - Create order (CUSTOMER role)
GET /api/orders/{id} - Get order by ID
GET /api/orders/customer/{customerId} - Get customer orders
GET /api/orders/restaurant/{restaurantId} - Get restaurant orders
PUT /api/orders/{id}/status - Update order status
DELETE /api/orders/{id} - Cancel order
```

### Order Tracking

```
GET /api/tracking/order/{orderId} - Track order
GET /api/tracking/customer/{customerId}/active - Get active orders
GET /api/tracking/order/{orderId}/timeline - Get order timeline
```

### Payments

```
GET /api/payments/options - Get payment options
POST /api/payments - Create payment
GET /api/payments/{paymentId} - Get payment details
GET /api/payments/order/{orderId} - Get payments by order
```

### Deliveries

```
GET /api/deliveries - Get all deliveries
GET /api/deliveries/{id} - Get delivery by ID
GET /api/deliveries/order/{orderId} - Get delivery by order
GET /api/deliveries/agent/{agentId} - Get agent deliveries
POST /api/deliveries/assign - Assign delivery
PUT /api/deliveries/{id}/status - Update delivery status
POST /api/deliveries/{id}/cancel - Cancel delivery
```

### Agent Operations (AGENT role)

```
GET /api/agents/{agentId}/deliveries/active - Get active deliveries
GET /api/agents/{agentId}/deliveries/history - Get delivery history
POST /api/agents/{agentId}/deliveries/{deliveryId}/accept - Accept delivery
POST /api/agents/{agentId}/deliveries/{deliveryId}/pickup - Mark as picked up
POST /api/agents/{agentId}/deliveries/{deliveryId}/complete - Complete delivery
PUT /api/agents/{agentId}/status - Toggle agent status
GET /api/agents/{agentId}/earnings - Get agent earnings
```

### Notifications (ADMIN role)

```
GET /api/templates - Get all message templates
POST /api/templates - Create template
PUT /api/templates/{id} - Update template
DELETE /api/templates/{id} - Delete template

GET /api/campaigns - Get all campaigns
POST /api/campaigns - Create campaign
POST /api/campaigns/{id}/send - Send campaign
GET /api/campaigns/{id}/analytics - Get campaign analytics
```

## 👥 User Roles

The system supports 4 user roles:

1. **CUSTOMER** - Browse restaurants, place orders, track deliveries
2. **OWNER** - Manage restaurants, menus, and orders
3. **AGENT** - Accept and complete deliveries
4. **ADMIN** - Manage users, view system stats, create campaigns

## 🔐 Authentication

All protected endpoints require a JWT token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

Get a token by calling `/api/auth/login` with valid credentials.

## 🗄️ Database Schema

The application uses MySQL with the following databases:

- `user_db` - User and authentication data
- `restaurant_db` - Restaurant and menu data
- `order_db` - Order data
- `payment_db` - Payment data
- `delivery_db` - Delivery and agent data
- `notification_db` - Notification templates and campaigns

## 🧪 Testing

### Test Users (Created by DataSeeder)

```
Admin: admin@fooddel.com / admin123
Owner: owner@fooddel.com / owner123
Agent: agent@fooddel.com / agent123
Customer: customer@fooddel.com / customer123
```

### Manual Testing

1. Login as customer and browse restaurants
2. Add items to cart and place order
3. Login as owner and manage orders
4. Login as agent and accept/complete deliveries
5. Login as admin and view system stats

## 📊 Monitoring

- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **Service Health**: GET /api/admin/health

## 🐛 Troubleshooting

### Services not starting

```bash
# Check logs
docker-compose logs <service-name>

# Restart specific service
docker-compose restart <service-name>

# Rebuild and restart
docker-compose up -d --build <service-name>
```

### Database connection issues

```bash
# Check MySQL is running
docker-compose ps mysqldb

# Check MySQL logs
docker-compose logs mysqldb
```

### Port conflicts

If ports are already in use, modify the ports in `docker-compose.yml`

## 📝 Development

### Building Services Locally

```bash
# Build all services
mvn clean package -DskipTests

# Build specific service
cd user-service
mvn clean package -DskipTests
```

### Running Services Locally (without Docker)

1. Start MySQL, Kafka, and Eureka
2. Update `application.yml` with localhost URLs
3. Run each service:

```bash
cd user-service
mvn spring-boot:run
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 📧 Contact

For questions or support, please open an issue in the GitHub repository.

---

**Built with ❤️ using Spring Boot and Microservices Architecture**
