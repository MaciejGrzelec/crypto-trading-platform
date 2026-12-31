# Architecture

This document describes the components configured in the working tree. For verification status,
endpoint inventory and known issues, see [Project state](PROJECT_STATE.md). Future work belongs
to the [roadmap](ROADMAP.md).

## System overview

The platform currently serves authenticated user profiles, preferences and watchlists. User Service
is the only business service. Three Spring applications provide routing, discovery and configuration.
The client obtains a token from Keycloak and sends business requests through API Gateway.

```mermaid
flowchart LR
    C[Client / Postman]
    subgraph Host[Spring applications on the host]
        G[API Gateway :8080]
        U[User Service :8081]
        E[Eureka :8761]
        S[Config Server :8888]
    end
    subgraph Compose[Docker Compose]
        K[Keycloak :8180]
        KD[(keycloak_db)]
        UD[(users_db :5433)]
    end
    R[config-repository]
    C -->|OIDC login| K
    C -->|Bearer JWT| G
    G -->|HTTP with bearer token| U
    U -->|JDBC| UD
    K -->|JDBC| KD
    G -.->|Registration and discovery| E
    U -.->|Registration| E
    G -.->|Configuration| S
    U -.->|Configuration| S
    S -.->|Local files| R
    G -.->|Issuer metadata and keys| K
    U -.->|Issuer metadata and keys| K
```

Solid arrows show client, business and database interactions. Dashed arrows show supporting
dependencies. JWT validation uses signing keys; the diagram does not imply a call to Keycloak
for every request.

## Modules and local runtime

The [root POM](../pom.xml) aggregates four Maven modules and manages Java 21, Spring Boot
4.1.3, the Spring Cloud 2025.1.5 BOM, MapStruct and springdoc. Each module has its own Spring
Boot entry point, POM and `src/main/resources/application.yml`.

| Module | Default port | Responsibility | Spring profiles |
|---|---:|---|---|
| [api-gateway](../api-gateway/pom.xml) | 8080 | WebFlux resource server and HTTP routing | Default; optional `dev` logging |
| [user-service](../user-service/pom.xml) | 8081 | Spring MVC resource server, business transactions and persistence | Default; optional `dev`; `test` for integration tests |
| [discovery-server](../discovery-server/src/main/resources/application.yml) | 8761 | Standalone Netflix Eureka registry | Default |
| [config-server](../config-server/src/main/resources/application.yml) | 8888 | Spring Cloud Config over local files | `native` explicitly active |

[Docker Compose](../docker-compose.yml) runs only the local infrastructure. Start the Spring
applications separately. Both PostgreSQL 17 instances have named volumes and readiness checks.

| Compose service | Host access | Purpose |
|---|---|---|
| `user-db` | `127.0.0.1:5433` → `5432` | `users_db`, owned by User Service |
| `keycloak-db` | Internal `keycloak-db:5432` only | `keycloak_db`, owned by Keycloak |
| `keycloak` | `127.0.0.1:8180` → `8080` | Keycloak 26.8.4 in `start-dev` mode; waits for its database |

## Configuration and discovery

- Gateway and User Service import Config Server directly via `CONFIG_SERVER_URL` (default
  `http://localhost:8888`). The import is required for normal startup. [User Service](../user-service/src/main/resources/application.yml)
  also supports optional local environment files and skips the server import under `test`.
- Config Server searches `file:./config-repository` and `file:../config-repository` relative
  to its working directory. [Shared configuration](../config-repository/application.yml) sets
  JWT, Eureka, logging and Actuator defaults. Application-specific files define ports, routes
  and persistence. The directory is configuration data, not a Maven module.
- `dev` enables `DEBUG` logging for `com.crypto`. [User Service's dev configuration](../config-repository/user-service-dev.yml)
  also enables formatted SQL, OpenAPI and Swagger UI. They are disabled by default. The local
  Swagger UI is served directly at `http://localhost:8081/swagger-ui/index.html`.
- Gateway and User Service use `EUREKA_URL` (default `http://localhost:8761/eureka/`).
  They prefer IP addresses and identify instances by application name and port. Eureka
  neither registers itself nor fetches another registry.

## Routing and communication

The [Gateway route](../config-repository/api-gateway.yml) `user-service-route` matches
`Path=/api/users/**` and targets `lb://user-service`. The path is preserved. The route is
explicit; Spring Cloud LoadBalancer resolves a service instance through Eureka at runtime.
There is no automatic publication of all registered services.

The request/response path uses synchronous HTTP semantics. Gateway uses non-blocking WebFlux;
User Service uses Spring MVC and blocking JPA/JDBC inside local transactions. There are no
business-to-business HTTP clients, external market data integrations, message brokers,
event producers or consumers. Keycloak is the external identity provider.

## Authentication, authorization and ownership

1. The [manual Keycloak setup](../README.md#3-configure-keycloak) specifies realm `crypto-platform`,
   public client `crypto-postman`, Authorization Code with PKCE S256, realm roles and an audience
   mapper. Compose does not provision these settings. The client handles login.
2. The client sends an access token in `Authorization: Bearer …`.
   [Gateway security](../api-gateway/src/main/java/com/crypto/gateway/config/SecurityConfig.java)
   requires authentication except for `/actuator/health` and `/actuator/info`.
3. [User Service security](../user-service/src/main/java/com/crypto/user/config/SecurityConfig.java)
   independently authenticates the forwarded bearer token. Both resource servers are stateless
   and use Spring Security JWT validation with issuer `KEYCLOAK_ISSUER_URI` (default
   `http://localhost:8180/realms/crypto-platform`) and audience `crypto-api`. User Service also
   permits its health, info and API documentation paths; enabling the documentation is profile-specific.
4. [KeycloakRoleConverter](../user-service/src/main/java/com/crypto/user/security/KeycloakRoleConverter.java)
   preserves scope authorities and maps string entries in `realm_access.roles` to `ROLE_*`.
   Controller methods require `USER` or `ADMIN`; the admin status check requires `ADMIN`.
5. [UserService](../user-service/src/main/java/com/crypto/user/service/UserService.java) requires
   a nonblank JWT `sub` for `/me` operations and resolves the local profile by `keycloak_subject`.
   Watchlist queries and mutations use the resulting local user UUID. Callers cannot select
   another owner, even with the `ADMIN` role.

## Persistence and consistency

The [User Service packages](../user-service/src/main/java/com/crypto/user/) separate controllers,
record DTOs, services, repositories, entities, security, configuration and exception handling.
MapStruct maps entities to response DTOs. Spring Data JPA and Hibernate use the PostgreSQL
schema managed by Flyway. [Persistence settings](../config-repository/user-service.yml) enable
schema validation and disable Open Session in View.

- `users` has a UUID primary key and a unique Keycloak subject. Profile initialization copies
  username and email from token claims on first insert. Repeating it preserves existing values.
  Keycloak owns credentials and identities; the application owns profile preferences.
- `watchlist_items.user_id` references `users.id` with cascading deletion. The unique pair
  `(user_id, asset_id)` prevents duplicate entries. The API validates the identifier's syntax
  without checking an asset catalog.
- [Repositories](../user-service/src/main/java/com/crypto/user/repository/) use PostgreSQL
  `INSERT ... ON CONFLICT ... DO NOTHING` for profile and watchlist creation. Removal matches
  both owner and asset. Read operations use read-only transactions; writes use local transactions.
- `UserProfile` uses JPA `@Version` for overlapping updates. The API exposes no client version
  precondition, so a later submission based on an old form can still overwrite newer preferences.
  Timestamps use `Instant` and PostgreSQL `TIMESTAMPTZ`.

## Error handling

Spring MVC Problem Details are enabled. Bean Validation checks required preferences and path
parameters. [GlobalExceptionHandler](../user-service/src/main/java/com/crypto/user/exception/GlobalExceptionHandler.java)
maps missing profiles to `404 PROFILE_NOT_FOUND` and optimistic locking failures to
`409 CONCURRENT_MODIFICATION`. A missing or blank subject on a user-specific operation raises
`403` through `ResponseStatusException`.

Security filters handle missing or invalid credentials (`401`) and denied access (`403`).
The controller advice does not define a shared error body for Gateway, security filters and MVC.

## Testing architecture

[User Service tests](../user-service/src/test/java/com/crypto/user/) include isolated role
conversion tests and a random-port `@SpringBootTest` using the JDK HTTP client. The working
tree imports a PostgreSQL 17 Testcontainer via `@ServiceConnection`. The [test profile](../user-service/src/test/resources/application-test.yml)
keeps Flyway and Hibernate validation enabled while disabling Config Client and Eureka.

The integration tests exercise the HTTP security chain, role conversion, application code
and persistence with a mocked `JwtDecoder`. They cannot establish signature, issuer, audience
or expiry validation, Keycloak provisioning, discovery or Gateway forwarding. See
[test evidence and gaps](PROJECT_STATE.md#tests-and-verification) before relying on them.

## Limitations and future boundaries

The local setup has one registry and one file-backed Config Server. Neither has application-level
access control configured. Host processes can reach User Service directly. Identical application
names and ports can collide in Eureka across hosts. These assumptions need review before deployment.

Market data, caching, portfolio valuation, paper trading, asynchronous events, notifications
and a browser client remain [planned](ROADMAP.md). The ownership of authoritative balances,
trade execution and portfolio projections remains open. Decide it before introducing portfolio
writes. Keep database access local to the owning service and remote calls outside database transactions.

## Architecture decision records

The [ADR directory](adr/) contains only a placeholder. No accepted ADRs are available to cite.
Record significant decisions there with the alternatives and consequences, especially asset
identification, financial data ownership and event delivery guarantees.
