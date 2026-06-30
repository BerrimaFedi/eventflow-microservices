# EventFlow Microservices

A full-stack event management platform built with Spring Boot 3 microservices, Spring Cloud, RabbitMQ messaging, and a containerized frontend.

## Architecture

```
                        ┌─────────────┐
                        │   Frontend  │
                        │  (Port 3000)│
                        └──────┬──────┘
                               │
                        ┌──────▼──────┐
                        │ API Gateway │  ← JWT validation (8080)
                        └──────┬──────┘
                               │
              ┌────────────────┼────────────────┐
              │                                 │
       ┌──────▼──────┐                  ┌───────▼──────┐
       │ User Service│◄─── Feign ───────│ Event Service│
       │   (8081)    │                  │   (8082)     │
       └─────────────┘                  └──────┬───────┘
                                               │ RabbitMQ
                                        ┌──────▼──────────────┐
                                        │ Notification Service │
                                        └─────────────────────┘
              │                                 │
       ┌──────▼─────────────────────────────────▼──────┐
       │               Discovery Server (Eureka 8761)   │
       └────────────────────────────────────────────────┘
```

## Services

| Service | Port | Description |
|---|---|---|
| Discovery Server | 8761 | Eureka service registry |
| API Gateway | 8080 | Routing + JWT authentication filter |
| User Service | 8081 | User registration, login, JWT issuance |
| Event Service | 8082 | Event management & seat reservations |
| Notification Service | — | Async notifications via RabbitMQ |
| RabbitMQ | 5672 / 15672 | Message broker (management UI on 15672) |
| Frontend | 3000 | Web UI (served via Nginx in Docker) |

## Tech Stack

- **Backend:** Java 17, Spring Boot 3, Spring Cloud (Gateway, Eureka, OpenFeign)
- **Security:** JWT (JJWT, HS256), 24h token expiry
- **Messaging:** RabbitMQ
- **Persistence:** Spring Data JPA / H2 (file-based via Docker volumes)
- **Frontend:** Vite, Vanilla JS
- **Build & Deploy:** Maven (multi-module), Docker, Docker Compose

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### Run with Docker Compose (recommended)

```bash
# Build all JARs
mvn clean package -DskipTests

# Start the full stack
docker-compose up --build
```

Services start in dependency order. Wait for the Eureka dashboard at `http://localhost:8761` to show all services registered before making API calls.

### Run services manually (development)

Start in this order:

```bash
cd discovery-server && mvn spring-boot:run   # wait until port 8761 is up
cd api-gateway      && mvn spring-boot:run
cd user-service     && mvn spring-boot:run
cd event-service    && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
```

Frontend (dev mode):

```bash
cd frontend && npm install && npm run dev    # http://localhost:5173
```

## API Reference (all via Gateway on port 8080)

### Auth

**Register**
```
POST /api/users/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "role": "USER"
}
```

**Login — returns JWT**
```
POST /api/users/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}
```

### Events (require `Authorization: Bearer <token>`)

**Create event**
```
POST /api/events
Authorization: Bearer <token>

{
  "title": "Spring Boot Workshop",
  "description": "Learn microservices",
  "date": "2026-06-01",
  "availableSeats": 50
}
```

**List events**
```
GET /api/events
```

**Reserve a seat**
```
POST /api/events/reserve?userId=1&eventId=1
Authorization: Bearer <token>
```

## Project Structure

```
eventflow-microservices/
├── discovery-server/       # Eureka Server
├── api-gateway/            # Spring Cloud Gateway + JWT filter
├── user-service/           # Auth & user management
├── event-service/          # Events, reservations, Feign client
├── notification-service/   # Async notifications (RabbitMQ consumer)
├── frontend/               # Vite frontend
├── docker-compose.yml
└── pom.xml                 # Multi-module Maven parent
```
