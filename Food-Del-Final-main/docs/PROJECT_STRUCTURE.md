# Project Structure

## Root Directory

```
Food-Del/
├── api-gateway/              # API Gateway Service (Port 8080)
├── delivery-service/         # Delivery Management Service (Port 8085)
├── eureka-server/           # Service Discovery (Port 8761)
├── frontend/                # React Frontend (Port 3000)
├── notification-service/    # Notification Service (Port 8086)
├── order-service/           # Order Management Service (Port 8083)
├── payment-service/         # Payment Processing Service (Port 8084)
├── restaurant-service/      # Restaurant Management Service (Port 8082)
├── user-service/            # User Management Service (Port 8081)
├── docs/                    # Documentation
├── scripts/                 # PowerShell utility scripts
├── sql/                     # SQL scripts
├── docker-compose.yml       # Docker Compose configuration
├── README.md               # Main documentation
└── .gitignore              # Git ignore rules
```

## Service Structure

Each microservice follows this structure:

```
service-name/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── [company]/
│   │   │           └── [service]/
│   │   │               ├── config/          # Configuration classes
│   │   │               ├── controller/      # REST controllers
│   │   │               ├── dto/            # Data Transfer Objects
│   │   │               ├── entity/         # JPA entities
│   │   │               ├── exception/      # Custom exceptions
│   │   │               ├── kafka/          # Kafka producers/consumers
│   │   │               ├── repository/     # Data repositories
│   │   │               ├── service/        # Business logic
│   │   │               └── Application.java # Main application
│   │   └── resources/
│   │       ├── application.yml             # Configuration
│   │       └── data.sql                    # Initial data (optional)
│   └── test/                               # Unit tests
├── target/                                 # Build output (ignored)
├── Dockerfile                              # Docker configuration
└── pom.xml                                # Maven configuration
```

## Frontend Structure

```
frontend/
├── src/
│   ├── app/
│   │   ├── components/          # Reusable components
│   │   │   ├── ui/             # shadcn/ui components
│   │   │   ├── AdminNav.jsx
│   │   │   ├── AgentNav.jsx
│   │   │   ├── OwnerNav.jsx
│   │   │   └── ...
│   │   ├── pages/              # Page components
│   │   │   ├── admin/          # Admin pages
│   │   │   ├── agent/          # Agent pages
│   │   │   ├── owner/          # Owner pages
│   │   │   └── ...
│   │   ├── services/           # API service layer
│   │   │   ├── apiClient.js
│   │   │   ├── authService.js
│   │   │   ├── orderService.js
│   │   │   └── ...
│   │   ├── utils/              # Utility functions
│   │   ├── App.jsx             # Main app component
│   │   └── routes.jsx          # Route configuration
│   ├── styles/                 # CSS files
│   └── main.jsx               # Entry point
├── public/                     # Static assets
├── node_modules/              # Dependencies (ignored)
├── package.json               # NPM configuration
├── vite.config.js            # Vite configuration
└── tailwind.config.js        # Tailwind configuration
```

## Documentation Structure

```
docs/
├── README.md                              # Docs index
├── CONTRIBUTING.md                        # Contribution guide
├── PROJECT_STRUCTURE.md                   # This file
├── START_HERE.md                         # Getting started guide
├── QUICK_INTEGRATION_SUMMARY.md          # Integration overview
├── MANUAL_TESTING_GUIDE_COMPLETE.md      # Testing guide
├── API_ENDPOINTS_REFERENCE.md            # API documentation
├── DELIVERY_AUTO_CREATE_STATUS.md        # Known issues
├── QUICK_TROUBLESHOOTING.md              # Troubleshooting
└── [other documentation files]
```

## Scripts Structure

```
scripts/
├── README.md                    # Scripts documentation
├── setup-owner-simple.ps1      # Setup test data
├── fix-kafka.ps1               # Fix Kafka issues
├── rebuild-*.ps1               # Service rebuild scripts
├── clear-data-simple.ps1       # Clear database
├── test-*.ps1                  # Testing scripts
├── create-delivery-for-order.ps1  # Manual delivery creation
└── prepare-git-push.ps1        # Git preparation
```

## SQL Structure

```
sql/
├── README.md                   # SQL documentation
├── seed-users.sql             # User seed data
├── setup-owner-data.sql       # Restaurant seed data
├── create-test-delivery.sql   # Test delivery data
├── create-assigned-delivery.sql  # Assigned delivery
└── clear-all-data.sql         # Clear all data
```

## Configuration Files

### Docker Compose
- `docker-compose.yml` - Defines all services, networks, and volumes

### Service Configuration
- Each service has `application.yml` or `application.properties`
- Configuration includes:
  - Database connection
  - Kafka settings
  - Eureka registration
  - Server port
  - Logging levels

### Frontend Configuration
- `.env.development` - Development environment variables
- `.env.production` - Production environment variables
- `vite.config.js` - Build configuration
- `tailwind.config.js` - Styling configuration

## Build Artifacts (Ignored)

These directories are in `.gitignore`:

```
# Backend
target/                 # Maven build output
*.class                # Compiled classes
*.jar                  # JAR files

# Frontend
node_modules/          # NPM dependencies
dist/                  # Build output
.env.local            # Local environment

# IDE
.idea/                # IntelliJ IDEA
.vscode/              # VS Code
*.iml                 # IntelliJ module files

# OS
.DS_Store             # macOS
Thumbs.db             # Windows
```

## Database Structure

### Databases
- `user_db` - User management
- `restaurant_db` - Restaurants and menus
- `order_db` - Orders and order items
- `delivery_db` - Deliveries and agents
- `payment_db` - Payments and transactions

### Key Tables

**user_db:**
- `users` - User accounts
- `roles` - User roles

**restaurant_db:**
- `restaurants` - Restaurant information
- `menu_items` - Menu items
- `categories` - Menu categories

**order_db:**
- `orders` - Customer orders
- `order_items` - Order line items
- `order_status_history` - Status tracking

**delivery_db:**
- `deliveries` - Delivery assignments
- `delivery_agents` - Agent information
- `agent_locations` - Real-time locations
- `agent_schedules` - Availability
- `agent_ratings` - Performance ratings

**payment_db:**
- `payments` - Payment transactions
- `payment_options` - Payment methods

## Port Allocation

| Service | Port | Purpose |
|---------|------|---------|
| Frontend | 3000 | React application |
| API Gateway | 8080 | Main entry point |
| User Service | 8081 | User management |
| Restaurant Service | 8082 | Restaurant management |
| Order Service | 8083 | Order processing |
| Payment Service | 8084 | Payment processing |
| Delivery Service | 8085 | Delivery management |
| Notification Service | 8086 | Notifications |
| Eureka Server | 8761 | Service discovery |
| Kafka | 9092 | Message broker |
| Zookeeper | 2181 | Kafka coordination |
| MySQL | 3307 | Database (mapped from 3306) |

## Network Architecture

```
┌─────────────┐
│   Browser   │
└──────┬──────┘
       │
       ↓
┌─────────────┐
│  Frontend   │ :3000
│   (React)   │
└──────┬──────┘
       │
       ↓
┌─────────────┐
│ API Gateway │ :8080
└──────┬──────┘
       │
       ├──→ User Service :8081
       ├──→ Restaurant Service :8082
       ├──→ Order Service :8083
       ├──→ Payment Service :8084
       ├──→ Delivery Service :8085
       └──→ Notification Service :8086
              │
              ↓
       ┌──────────────┐
       │    MySQL     │ :3307
       └──────────────┘
              │
              ↓
       ┌──────────────┐
       │    Kafka     │ :9092
       └──────────────┘
```

## Development Workflow

1. **Code Changes** → Edit service code
2. **Build** → Run rebuild script
3. **Test** → Run test scripts
4. **Commit** → Git commit
5. **Push** → Git push

## Deployment Workflow

1. **Prepare** → Run `prepare-git-push.ps1`
2. **Review** → Check staged files
3. **Commit** → Commit changes
4. **Push** → Push to repository
5. **Deploy** → Docker Compose on server
