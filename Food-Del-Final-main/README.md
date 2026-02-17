# Food Delivery System

A complete microservices-based food delivery platform with customer ordering, restaurant management, delivery tracking, and admin dashboard.

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- Node.js 18+ (for frontend development)
- Java 17+ (for backend development)

### Start the System
```powershell
# Start all services
docker-compose up -d

# Wait 30 seconds for services to initialize
```

### Access the Application
- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761

### Test Accounts
| Role | Email | Password |
|------|-------|----------|
| Customer | customer@fooddel.com | password |
| Owner | owner@fooddel.com | password |
| Agent | agent@fooddel.com | password |
| Admin | admin@fooddel.com | password |

## 📋 System Architecture

### Microservices
- **User Service** (8081) - Authentication & user management
- **Restaurant Service** (8082) - Restaurant & menu management
- **Order Service** (8083) - Order processing & tracking
- **Payment Service** (8084) - Payment processing
- **Delivery Service** (8085) - Delivery assignment & tracking
- **Notification Service** (8086) - Email/SMS notifications
- **API Gateway** (8080) - Request routing & authentication
- **Eureka Server** (8761) - Service discovery

### Infrastructure
- **MySQL** (3307) - Database
- **Kafka** (9092) - Event streaming
- **Zookeeper** (2181) - Kafka coordination

### Frontend
- React + Vite
- TailwindCSS + shadcn/ui
- Real-time updates via WebSocket

## 📖 Documentation

All documentation is in the `docs/` folder:

### Getting Started
- [START_HERE.md](docs/START_HERE.md) - Complete system guide
- [QUICK_INTEGRATION_SUMMARY.md](docs/QUICK_INTEGRATION_SUMMARY.md) - Integration overview
- [QUICK_START_COMMANDS.md](docs/QUICK_START_COMMANDS.md) - Common commands

### Setup & Configuration
- [DEPLOYMENT_CHECKLIST.md](docs/DEPLOYMENT_CHECKLIST.md) - Deployment guide
- [DOCKER_STARTUP_VERIFICATION.md](docs/DOCKER_STARTUP_VERIFICATION.md) - Verify services
- [CLEAR_DATA_INSTRUCTIONS.md](docs/CLEAR_DATA_INSTRUCTIONS.md) - Reset database

### Testing
- [MANUAL_TESTING_GUIDE_COMPLETE.md](docs/MANUAL_TESTING_GUIDE_COMPLETE.md) - Testing guide
- [API_ENDPOINTS_REFERENCE.md](docs/API_ENDPOINTS_REFERENCE.md) - API documentation

### Known Issues
- [DELIVERY_AUTO_CREATE_STATUS.md](docs/DELIVERY_AUTO_CREATE_STATUS.md) - Delivery creation workaround
- [QUICK_TROUBLESHOOTING.md](docs/QUICK_TROUBLESHOOTING.md) - Common issues

## 🛠️ Development

### Frontend Development
```bash
cd frontend
npm install
npm run dev
```

### Backend Development
Each service can be built independently:
```powershell
# Build specific service
.\scripts\rebuild-delivery-simple.ps1
.\scripts\rebuild-order-docker.ps1
.\scripts\rebuild-restaurant.ps1
```

### Database Management
```powershell
# Setup test data
.\scripts\setup-owner-simple.ps1

# Clear all data
.\scripts\clear-data-simple.ps1
```

See [sql/README.md](sql/README.md) for SQL scripts and database management.

## 🔧 Utility Scripts

All scripts are in the `scripts/` folder. See [scripts/README.md](scripts/README.md) for details.

| Script | Purpose |
|--------|---------|
| `fix-kafka.ps1` | Fix Kafka connection issues |
| `setup-owner-simple.ps1` | Create test restaurant data |
| `create-delivery-for-order.ps1` | Manually create delivery |
| `clear-data-simple.ps1` | Clear all test data |
| `monitor-services.ps1` | Monitor service health |

### Running Scripts
```powershell
# From project root
.\scripts\script-name.ps1

# Or with execution policy bypass
powershell -ExecutionPolicy Bypass -File .\scripts\script-name.ps1
```

## ⚠️ Known Limitations

### Manual Delivery Creation
Currently, deliveries must be created manually after an order reaches READY status:
```powershell
.\scripts\create-delivery-for-order.ps1 -OrderId <ORDER_ID>
```
See [DELIVERY_AUTO_CREATE_STATUS.md](docs/DELIVERY_AUTO_CREATE_STATUS.md) for details.

## 📊 Features

### Customer Features
- ✅ Browse restaurants and menus
- ✅ Add items to cart
- ✅ Place orders
- ✅ Make payments
- ✅ Track order status
- ✅ View order history

### Restaurant Owner Features
- ✅ Manage restaurants
- ✅ Manage menu items
- ✅ View and update orders
- ✅ View analytics
- ✅ Update order status

### Delivery Agent Features
- ✅ View delivery queue
- ✅ Accept deliveries
- ✅ Update delivery status
- ✅ View earnings
- ✅ View delivery history

### Admin Features
- ✅ View system statistics
- ✅ Manage users
- ✅ Manage restaurants
- ✅ View all orders
- ⏳ Promotional campaigns (partial)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📝 License

This project is for educational purposes.

## 🆘 Support

For issues and questions:
1. Check [QUICK_TROUBLESHOOTING.md](docs/QUICK_TROUBLESHOOTING.md)
2. Review relevant documentation in `docs/`
3. Check service logs: `docker logs <service-name>`

## 🎯 Project Status

| Component | Status |
|-----------|--------|
| User Service | ✅ Complete |
| Restaurant Service | ✅ Complete |
| Order Service | ✅ Complete |
| Payment Service | ✅ Complete |
| Delivery Service | ⚠️ Manual step required |
| Frontend | ✅ Complete |
| API Gateway | ✅ Complete |
| Authentication | ✅ Complete |
| Real-time Updates | ✅ Complete |

**Overall**: 95% Complete - Fully functional with one manual workaround
