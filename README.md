# Enterprise Payment Processing Platform

A microservices-based payment processing system built with Java 17, Spring Boot, Redis, and MySQL.

## Architecture
Client → payment-service (8081)
↓
validation-service (8082)
fraud-service (8083)
↓
reconciliation-service (8084)
## Services

| Service | Port | Description |
|---|---|---|
| payment-service | 8081 | Accepts and processes payments |
| validation-service | 8082 | Validates payment rules |
| fraud-service | 8083 | Detects fraudulent payments |
| reconciliation-service | 8084 | Reconciles payment states |

## Tech Stack

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- MySQL
- Redis (Idempotency + Caching)
- Resilience4j (Rate Limiting + Circuit Breaker)
- WebClient (Inter-service communication)
- ExecutorService + CountDownLatch (Parallel processing)

## Prerequisites

- Java 17
- Maven
- MySQL
- Redis

## Setup Instructions

### 1. Clone the repository
```bash
git clone https://github.com/yourusername/enterprise-payment-platform.git
cd enterprise-payment-platform
```

### 2. Set up MySQL
```sql
CREATE DATABASE payment_db;
```

### 3. Configure each service
```bash
# Copy example config and fill in your values
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

### 4. Start Redis (WSL on Windows)
```bash
wsl
sudo service redis-server start
```

### 5. Run each service in separate terminals
```bash
# Terminal 1
cd payment-service
./mvnw spring-boot:run

# Terminal 2
cd validation-service
./mvnw spring-boot:run

# Terminal 3
cd fraud-service
./mvnw spring-boot:run

# Terminal 4
cd reconciliation-service
./mvnw spring-boot:run
```

## API Endpoints

### Payment Service (port 8081)
| Method | URL | Description |
|---|---|---|
| POST | /api/payments/initiate | Create new payment |
| GET | /api/payments/{paymentId} | Get payment by ID |

### Validation Service (port 8082)
| Method | URL | Description |
|---|---|---|
| POST | /api/validation/validate | Validate payment |

### Fraud Service (port 8083)
| Method | URL | Description |
|---|---|---|
| POST | /api/fraud/check | Check for fraud |

### Reconciliation Service (port 8084)
| Method | URL | Description |
|---|---|---|
| POST | /api/reconciliation/reconcile | Reconcile payment |
| GET | /api/reconciliation/mismatches | Get all mismatches |

## Payment Flow
1.Client sends payment request with unique paymentId
2.payment-service checks Redis — duplicate request? return cached result
3.validation-service + fraud-service called IN PARALLEL using ExecutorService
4.Both must pass — otherwise payment marked as FAILED
5.Success — payment saved to MySQL, result cached in Redis for 24 hours
6.reconciliation-service runs every 1 minute via @Scheduled job

## Key Features

- **Idempotency** — duplicate payments prevented using Redis TTL
- **Parallel Processing** — validation and fraud check run simultaneously
- **Rate Limiting** — 500 requests/second per merchant via Resilience4j
- **Circuit Breaker** — prevents cascading failures across services
- **Scheduled Reconciliation** — automatic payment state verification