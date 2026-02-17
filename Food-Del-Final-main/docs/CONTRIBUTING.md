# Contributing to Food Delivery System

Thank you for your interest in contributing!

## Development Setup

### Prerequisites
- Docker Desktop
- Java 17+
- Node.js 18+
- Maven 3.8+
- Git

### Initial Setup
```bash
# Clone the repository
git clone <repository-url>
cd Food-Del

# Start infrastructure
docker-compose up -d mysqldb kafka zookeeper eureka-server

# Wait for services to be healthy
docker-compose ps
```

### Running Services Locally

#### Backend Services
```bash
# Each service can run in IDE or via Maven
cd user-service
mvn spring-boot:run
```

#### Frontend
```bash
cd frontend
npm install
npm run dev
```

## Code Style

### Java
- Follow Spring Boot best practices
- Use Lombok for boilerplate reduction
- Add JavaDoc for public APIs
- Use meaningful variable names

### JavaScript/React
- Use functional components with hooks
- Follow ESLint configuration
- Use Tailwind CSS for styling
- Keep components small and focused

## Making Changes

### Branch Naming
- `feature/description` - New features
- `fix/description` - Bug fixes
- `docs/description` - Documentation
- `refactor/description` - Code refactoring

### Commit Messages
```
type(scope): subject

body (optional)

footer (optional)
```

Types: feat, fix, docs, style, refactor, test, chore

Example:
```
feat(delivery): add automatic delivery creation

- Implement webhook endpoint
- Add REST call from order service
- Update delivery service listener

Closes #123
```

## Testing

### Backend Tests
```bash
cd <service-name>
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

### Integration Testing
Use the manual testing guide:
```bash
# See docs/MANUAL_TESTING_GUIDE_COMPLETE.md
```

## Pull Request Process

1. **Create a branch** from `main`
2. **Make your changes** with clear commits
3. **Test thoroughly** - all features must work
4. **Update documentation** if needed
5. **Submit PR** with description of changes

### PR Checklist
- [ ] Code builds without errors
- [ ] All tests pass
- [ ] Documentation updated
- [ ] No merge conflicts
- [ ] Follows code style guidelines
- [ ] Tested manually

## Project Structure

```
Food-Del/
├── api-gateway/          # API Gateway service
├── user-service/         # User management
├── restaurant-service/   # Restaurant & menu
├── order-service/        # Order processing
├── payment-service/      # Payment handling
├── delivery-service/     # Delivery tracking
├── notification-service/ # Notifications
├── eureka-server/        # Service discovery
├── frontend/            # React frontend
├── docs/                # Documentation
└── docker-compose.yml   # Docker configuration
```

## Common Tasks

### Adding a New Endpoint
1. Create DTO classes
2. Add controller method
3. Implement service logic
4. Add repository method if needed
5. Update API documentation
6. Test the endpoint

### Adding a New Feature
1. Design the feature
2. Update database schema if needed
3. Implement backend services
4. Create frontend components
5. Integrate frontend with backend
6. Test end-to-end
7. Document the feature

### Fixing a Bug
1. Reproduce the bug
2. Write a test that fails
3. Fix the bug
4. Verify test passes
5. Test manually
6. Document the fix

## Database Changes

### Schema Updates
```sql
-- Add migration script in appropriate service
-- Example: delivery-service/src/main/resources/db/migration/
```

### Test Data
```sql
-- Add to setup scripts
-- Example: setup-owner-data.sql
```

## Docker

### Building Images
```bash
# Build specific service
docker-compose build <service-name>

# Build all services
docker-compose build
```

### Debugging Services
```bash
# View logs
docker logs <service-name>

# Follow logs
docker logs -f <service-name>

# Enter container
docker exec -it <service-name> bash
```

## Troubleshooting Development Issues

### Port Already in Use
```bash
# Find process using port
netstat -ano | findstr :8080

# Kill process (Windows)
taskkill /PID <pid> /F
```

### Maven Build Fails
```bash
# Clean and rebuild
mvn clean install -DskipTests
```

### Docker Issues
```bash
# Reset Docker
docker-compose down -v
docker system prune -a
```

## Getting Help

- Check existing documentation in `docs/`
- Review closed issues and PRs
- Ask questions in discussions
- Contact maintainers

## Code of Conduct

- Be respectful and inclusive
- Provide constructive feedback
- Help others learn and grow
- Focus on what's best for the project

## License

By contributing, you agree that your contributions will be licensed under the same license as the project.
