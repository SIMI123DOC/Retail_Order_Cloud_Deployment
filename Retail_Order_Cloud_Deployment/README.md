# Retail Order Management – Cloud Deployment Assignment

## Stack
- Java 17 + Spring Boot REST API
- MySQL 8.4 LTS
- Docker multi-stage build; runtime uses non-root `appuser`
- Docker Compose for local integration

## Run locally
Prerequisites: Docker Desktop (or Docker Engine) with the Compose plugin.

```bash
docker compose up --build -d
docker compose ps
curl http://localhost:8080/api/health
curl http://localhost:8080/api/orders
curl -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d "{\"customerName\":\"Asha\",\"amount\":2499.50}"
docker compose logs app
```

Expected health response includes `"status":"UP"`, `"database":"connected"` and a MySQL `8.4.x` version. `orders` is a count and will be at least 1 because schema initialization inserts one sample order.

Stop:
```bash
docker compose down
```
Remove local database data too (destructive):
```bash
docker compose down -v
```

## Endpoints
- `GET /api/health` – executes SQL against MySQL and reports the server version and order count.
- `GET /api/orders` – lists orders.
- `POST /api/orders` – creates an order. JSON: `{"customerName":"Asha","amount":2499.50}`.
- `GET /actuator/health` – Spring Boot Actuator health endpoint.

## Cloud design summary
AWS: Route 53 → AWS WAF → Application Load Balancer → ECS on Fargate across at least two Availability Zones. ECS tasks access private Amazon RDS for MySQL 8.4. Store static files/exports and database backup copies in S3. Store credentials in Secrets Manager. Use ECR for images, CloudWatch for logs/metrics/alarms, and ECS Service Auto Scaling.

For 5,000 concurrent users, load test and size from measured throughput/latency; start with multiple tasks across AZs and scale on CPU, memory, and request/latency metrics. Use RDS Multi-AZ, connection pooling, indexes, caching where appropriate, and queue long-running work. 5,000 concurrent users is a requirement to validate, not a capacity guarantee from this sample.
