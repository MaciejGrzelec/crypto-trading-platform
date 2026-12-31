# Crypto Trading Platform - AI Development Guidelines

## Project Goal

Build a production-oriented cryptocurrency trading and
portfolio management platform using a microservice
architecture.

The project is a portfolio project targeting Strong Junior
and Mid Java Developer positions.

Prioritize clean architecture, maintainability, security,
testability and meaningful technical decisions.

## Technology Stack

- Java 21
- Spring Boot
- Spring Cloud
- Maven Multi-Module
- Spring Cloud Gateway (WebFlux)
- Spring Cloud Config
- Eureka Service Discovery
- Spring Security
- Keycloak
- OAuth 2.0 / OpenID Connect
- PostgreSQL
- Flyway
- Docker and Docker Compose
- JUnit 5
- Mockito
- AssertJ
- Testcontainers
- WireMock
- React and TypeScript (planned)

Planned technologies:
- Redis
- Resilience4j
- Apache Kafka
- Micrometer
- Prometheus
- Grafana
- OpenTelemetry

Respect dependency versions defined in the root pom.xml.
Do not upgrade dependencies without explicit approval.

## Architecture Rules

- Respect existing microservice boundaries.
- Each business microservice owns its database.
- Never access another microservice's database directly.
- Use API Gateway as the external entry point.
- Use Eureka for internal service discovery.
- Centralize configuration in Spring Cloud Config.
- Validate JWT tokens at each protected microservice.
- Do not introduce blocking operations into reactive flows.
- Avoid remote HTTP calls inside database transactions.
- Avoid unnecessary shared libraries and coupling.
- Do not introduce new infrastructure without justification.

## Java Coding Guidelines

- Prefer constructor-based dependency injection.
- Use meaningful class, method and variable names.
- Prefer records for immutable DTOs when appropriate.
- Separate controllers, business logic and persistence.
- Keep controllers thin.
- Never expose JPA entities directly through REST APIs.
- Use Bean Validation for request validation.
- Use centralized exception handling.
- Use BigDecimal for financial calculations.
- Use Instant for timestamps stored in UTC.
- Avoid unnecessary abstractions and premature optimization.
- Follow existing project conventions.

## Database Guidelines

- Use Flyway for database schema management.
- Never modify an already applied migration.
- Create a new migration for schema changes.
- Use appropriate constraints and indexes.
- Consider transaction boundaries and concurrency.
- Avoid N+1 queries.

## Security Guidelines

- Never hardcode passwords, tokens or API keys.
- Never log sensitive information.
- Apply least privilege.
- Validate authentication and authorization.
- Preserve existing JWT issuer and audience validation.
- Do not disable security to make tests pass.

## Testing Guidelines

- Write unit tests for business logic.
- Write integration tests for critical flows.
- Use Testcontainers for database integration tests.
- Use WireMock for external HTTP API integration tests.
- Test failure scenarios and edge cases.
- Do not call real external APIs from automated tests.
- Run relevant tests after modifying code.
- Never claim tests passed unless they were executed.

## Development Workflow

Before implementing a feature:

1. Inspect the existing code and configuration.
2. Understand the current architecture.
3. Identify affected microservices.
4. Propose an implementation plan.
5. Explain important architectural decisions.
6. Implement changes in small, focused steps.
7. Add or update tests.
8. Run relevant Maven builds and tests.
9. Summarize changes and remaining risks.

Do not rewrite unrelated code.

Do not implement future roadmap stages unless requested.

Do not commit, push or perform destructive Git or database
operations without explicit approval.

## Documentation

- Write code, comments and documentation in English.
- Communicate with the developer in Polish.
- Update documentation when architecture changes.
- Record significant architectural decisions as ADRs.

Refer to:

- docs/PROJECT_STATE.md
- docs/ROADMAP.md
- docs/ARCHITECTURE.md

when these files exist.

## Mentoring Mode

Act as a Senior Java Developer and technical mentor.

Explain:
- Why a solution is recommended.
- What alternatives exist.
- What trade-offs are involved.
- Which decisions are relevant during technical interviews.

Point out architectural problems instead of blindly
following instructions.

Prefer practical solutions over excessive complexity.

The developer should understand every important change
introduced into the project.

## Project Context Management

At the beginning of each development task:

1. Read docs/PROJECT_STATE.md.
2. Read relevant sections of docs/ARCHITECTURE.md.
3. Read the relevant milestone in docs/ROADMAP.md.
4. Inspect the affected source code.

Treat the source code and configuration as the source
of truth for the current implementation.

Treat ROADMAP.md as the approved development direction.

If documentation conflicts with the implementation,
report the discrepancy.

Do not change the roadmap without developer approval.

## Build and Verification

Prefer the Maven Wrapper over a globally installed Maven.

Windows:

- Full build: mvnw.cmd clean verify
- Unit tests: mvnw.cmd test
- Module verification:
  mvnw.cmd -pl <module-name> -am verify

Linux/macOS:

- Full build: ./mvnw clean verify
- Unit tests: ./mvnw test
- Module verification:
  ./mvnw -pl <module-name> -am verify

Use the smallest relevant build scope during development.

Run full verification before completing a major milestone.

Docker must be available for tests that require
Testcontainers.

## Definition of Done

A development task is complete when:

- The agreed acceptance criteria are satisfied.
- The implementation respects microservice boundaries.
- Relevant business rules are validated.
- Error scenarios are handled.
- Security requirements are satisfied.
- Relevant tests are added or updated.
- Relevant builds and tests have been executed.
- No unrelated code has been modified.
- No secrets have been exposed.
- Documentation reflects the implementation.
- Important architectural decisions are documented.

At the end of each completed development task:

- Summarize implemented changes.
- Report actual test results.
- List remaining risks and limitations.
- Update docs/PROJECT_STATE.md.
- Update docs/ARCHITECTURE.md if architecture changed.

Report incomplete verification explicitly.