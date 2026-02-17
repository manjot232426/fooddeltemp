# Starting the Backend Services

## Prerequisites
- Docker Desktop must be running
- Ensure ports 8080-8086, 3307, 9092, 2181, 8761 are available

## Start Backend Services

Open a new terminal and run:

```bash
docker-compose up --build
```

This will start all the backend services:
- MySQL Database (port 3307)
- Zookeeper (port 2181)
- Kafka (port 9092)
- Eureka Server (port 8761)
- API Gateway (port 8080)
- User Service (port 8081)
- Restaurant Service (port 8082)
- Order Service (port 8083)
- Payment Service (port 8084)
- Delivery Service (port 8085)
- Notification Service (port 8086)

## Verify Services

Once all services are up, you can verify:
- Eureka Dashboard: http://localhost:8761
- API Gateway: http://localhost:8080
- Frontend: http://localhost:3000

## Stop Services

Press `Ctrl+C` in the terminal where docker-compose is running, then:

```bash
docker-compose down
```

To remove volumes as well:

```bash
docker-compose down -v
```
