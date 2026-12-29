# crypto-trading-platform

# Crypto Trading Platform

A microservice-based cryptocurrency portfolio management and paper trading platform built with Java 21 and Spring Boot.

The project focuses on distributed systems, API security, concurrency control, and backend development.

> **Status:** Active development. Infrastructure, authentication, and user management are implemented. Market data, portfolio management, and paper trading are planned.

## Tech Stack

- **Backend:** Java 21, Spring Boot 4, Spring Cloud, Maven
- **Security:** Spring Security, Keycloak, OAuth 2.0, OIDC, JWT
- **Database:** PostgreSQL, Spring Data JPA, Hibernate, Flyway
- **Infrastructure:** Docker, Docker Compose, Eureka, Spring Cloud Config
- **Testing:** JUnit, Mockito, AssertJ, Testcontainers
- **Tools:** MapStruct, Swagger UI, Spring Boot Actuator

## Architecture

```mermaid
flowchart TD
    Client -->|Authentication| Keycloak
    Client -->|JWT| Gateway[API Gateway]
    Gateway --> User[User Service]
    Gateway -.-> Eureka[Discovery Server]
    User -.-> Eureka
    Gateway -.-> Config[Config Server]
    User -.-> Config
    User --> UserDB[(PostgreSQL)]
    Keycloak --> AuthDB[(PostgreSQL)]
```

| Service | Port | Responsibility |
|---------|------|----------------|
| API Gateway | 8080 | Routing, JWT validation and load balancing |
| User Service | 8081 | Profiles, preferences and watchlists |
| Discovery Server | 8761 | Service registration and discovery |
| Config Server | 8888 | Centralized configuration |
| Keycloak | 8180 | Authentication and authorization |

## Features

- Centralized configuration and service discovery
- API Gateway with dynamic routing and load balancing
- OAuth 2.0 Authorization Code Flow with PKCE
- JWT validation and role-based access control (`USER`, `ADMIN`)
- User profiles and currency preferences (USD, EUR, PLN)
- Personal cryptocurrency watchlists
- Resource ownership verification
- Optimistic locking and duplicate prevention
- Database migrations with Flyway
- REST API validation and structured error handling
- Integration testing with PostgreSQL Testcontainers

## Getting Started

### Prerequisites

- JDK 21
- Docker and Docker Compose
- Git
- Postman

### 1. Configure environment variables

```bash
cp .env.example .env
```

Set your PostgreSQL and Keycloak credentials in `.env`.

### 2. Start infrastructure

```bash
docker compose up -d
```

### 3. Configure Keycloak

Open [Keycloak Admin Console](http://localhost:8180) and configure:

- Realm: `crypto-platform`
- Realm roles: `USER`, `ADMIN`
- Public client: `crypto-postman`
- Standard Flow with PKCE (`S256`)
- Redirect URI: `https://oauth.pstmn.io/v1/browser-callback`
- Access token audience mapper: `crypto-api`

Create test users and assign the appropriate roles.

### 4. Start microservices

Run each command in a separate terminal, in the following order:

```bash
./mvnw -pl discovery-server spring-boot:run
./mvnw -pl config-server spring-boot:run
./mvnw -pl user-service spring-boot:run
./mvnw -pl api-gateway spring-boot:run
```

On Windows, use `.\mvnw.cmd` instead of `./mvnw`.

## API Endpoints

Base URL: `http://localhost:8080`

All protected endpoints require a Bearer access token obtained from Keycloak.

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/me` | Initialize profile |
| GET | `/api/users/me` | Get current profile |
| PUT | `/api/users/me/preferences` | Update preferences |
| GET | `/api/users/me/watchlist` | Get watchlist |
| PUT | `/api/users/me/watchlist/{assetId}` | Add asset |
| DELETE | `/api/users/me/watchlist/{assetId}` | Remove asset |
| GET | `/api/users/admin/status` | Verify admin access |
| GET | `/api/users/status` | Check authenticated access |

Initialize your profile before accessing preferences or watchlists.

## Useful Links

- [Eureka Dashboard](http://localhost:8761)
- [Keycloak](http://localhost:8180)
- [Gateway Health](http://localhost:8080/actuator/health)
- [User Service Health](http://localhost:8081/actuator/health)
- [Swagger UI](http://localhost:8081/swagger-ui/index.html) (`dev` profile)

## Testing

```bash
./mvnw clean verify
```

Docker is required for integration tests using Testcontainers.

## Roadmap

- [x] Microservice infrastructure
- [x] Authentication and authorization
- [x] User profiles, preferences and watchlists
- [ ] Market Data Service
- [ ] Redis caching and Resilience4j
- [ ] Portfolio management and valuation
- [ ] Paper trading and virtual balances
- [ ] Kafka and event-driven communication
- [ ] Price alerts and notifications
- [ ] React and TypeScript frontend
- [ ] Observability and CI/CD

## Disclaimer

This is an educational portfolio project under active development. No real funds or cryptocurrency transactions are involved.