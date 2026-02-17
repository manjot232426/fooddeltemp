# Utility Scripts

PowerShell scripts for managing the Food Delivery System.

## Setup Scripts

### `setup-owner-simple.ps1`
Creates test restaurant and menu data for the owner account.
```powershell
.\setup-owner-simple.ps1
```

### `setup-owner-data.ps1`
Advanced setup with detailed restaurant data.
```powershell
.\setup-owner-data.ps1
```

## Service Management

### `fix-kafka.ps1`
Fixes Kafka connection issues by restarting services in correct order.
```powershell
.\fix-kafka.ps1
```

### `rebuild-delivery-simple.ps1`
Rebuilds and restarts the delivery service.
```powershell
.\rebuild-delivery-simple.ps1
```

### `rebuild-order-docker.ps1`
Rebuilds and restarts the order service.
```powershell
.\rebuild-order-docker.ps1
```

### `rebuild-restaurant.ps1`
Rebuilds and restarts the restaurant service.
```powershell
.\rebuild-restaurant.ps1
```

### `rebuild-services.ps1`
Rebuilds all services.
```powershell
.\rebuild-services.ps1
```

### `monitor-services.ps1`
Monitors the health of all services.
```powershell
.\monitor-services.ps1
```

## Data Management

### `clear-data-simple.ps1`
Clears all test data from the database.
```powershell
.\clear-data-simple.ps1
```

### `clear-all-data.ps1`
Advanced data clearing with options.
```powershell
.\clear-all-data.ps1
```

### `clear-db.ps1`
Clears specific database tables.
```powershell
.\clear-db.ps1
```

## Testing Scripts

### `test-complete-flow.ps1`
Tests the complete order-to-delivery flow.
```powershell
.\test-complete-flow.ps1
```

### `test-order-tracking.ps1`
Tests order tracking functionality.
```powershell
.\test-order-tracking.ps1
```

### `test-admin-features.ps1`
Tests admin dashboard features.
```powershell
.\test-admin-features.ps1
```

### `test-owner-features.ps1`
Tests owner dashboard features.
```powershell
.\test-owner-features.ps1
```

### `test-promotional-messages.ps1`
Tests promotional message system.
```powershell
.\test-promotional-messages.ps1
```

## Deployment

### `deploy-all-features.ps1`
Deploys all features to production.
```powershell
.\deploy-all-features.ps1
```

### `prepare-git-push.ps1`
Prepares repository for Git push.
```powershell
.\prepare-git-push.ps1
```

## Workaround Scripts

### `create-delivery-for-order.ps1`
Manually creates a delivery for an order (temporary workaround).
```powershell
.\create-delivery-for-order.ps1 -OrderId 1
```

### `reset-kafka-topics.ps1`
Resets Kafka topics to clear old messages.
```powershell
.\reset-kafka-topics.ps1
```

## Usage Notes

- Run scripts from the project root directory
- Ensure Docker is running before executing service scripts
- Some scripts require PowerShell execution policy bypass:
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\scripts\script-name.ps1
  ```

## Common Workflows

### Initial Setup
```powershell
.\fix-kafka.ps1
.\setup-owner-simple.ps1
```

### Reset Everything
```powershell
.\clear-data-simple.ps1
docker-compose restart
.\setup-owner-simple.ps1
```

### Rebuild After Code Changes
```powershell
.\rebuild-delivery-simple.ps1
# or
.\rebuild-order-docker.ps1
```

### Test Complete System
```powershell
.\test-complete-flow.ps1
```
