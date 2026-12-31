# Roadmap

This is the approved development sequence for an educational paper trading platform. No real
funds or exchange orders are in scope. See [Project state](PROJECT_STATE.md) for current status
and [Architecture](ARCHITECTURE.md) for existing component boundaries and local configuration.

The milestones below define intended outcomes. Keep decisions proportional to the business
problem, document significant trade-offs in [ADRs](adr/), and use automated tests to demonstrate
failure behavior. For implementation milestones, record full Maven verification and relevant
runtime checks before marking work complete. Stabilization belongs to 04.

## 01 - Project Initialization

- **Business objective:** Give contributors a common Java project layout and dependency baseline.
- **Scope:** Root Maven parent and aggregator, child POMs, Java toolchain configuration and wrapper.
- **Technical concepts:** Maven inheritance vs. aggregation, dependency management, Spring Cloud BOM.
- **Dependencies:** None.
- **Acceptance criteria:** The root declares Java 21 and shared versions. Every listed module has
  a POM inheriting the root parent. Both wrapper scripts and the pinned Maven distribution are present.
- **Interview topics:** How does a BOM affect dependency resolution? When does a shared parent create coupling?

## 02 - User Service & API Gateway

- **Business objective:** Give clients a stable entry point to User Service as service addresses change.
- **Scope:** Register services with Eureka, load shared and service-specific configuration, and route
  user requests through Gateway.
- **Technical concepts:** WebFlux, Spring MVC, service discovery, client-side load balancing, Config Client.
- **Dependencies:** 01.
- **Acceptance criteria:** Start the four applications using the documented local setup. Confirm that
  clients load their configuration and register with Eureka. Demonstrate a request reaching User Service
  through the configured Gateway route with its path intact. Check behavior with no available instance.
- **Interview topics:** What is resolved dynamically? Why can a blocking call harm a reactive gateway?

## 03 - Security & Identity Management

- **Business objective:** Restrict access to authenticated users and reserve administrative operations for admins.
- **Scope:** Keycloak setup, Authorization Code with PKCE, independent JWT validation, realm roles and scopes.
- **Technical concepts:** OAuth 2.0, OIDC, resource servers, signing keys, issuer, audience, method security.
- **Dependencies:** 02.
- **Acceptance criteria:** Reproduce the client login and a successful authenticated request through Gateway.
  Verify that both resource servers reject missing, expired, incorrectly signed, wrong-issuer and
  wrong-audience tokens. Demonstrate `403` for an ordinary user and success for an administrator on
  the admin check. Keep real token validation enabled for these checks.
- **Interview topics:** Why validate twice? How do ID and access tokens differ? When should an API return `401` or `403`?

## 04 - User Service Development

- **Business objective:** Let each user manage a private profile, preferences and watchlist reliably.
- **Scope:** PostgreSQL schema, profile initialization, preference updates, watchlist operations,
  validation, API errors, documentation and **User Service stabilization**.
- **Technical concepts:** JPA transaction boundaries, Flyway, database uniqueness, idempotency,
  optimistic locking, Testcontainers and ownership derived from the token subject.
- **Dependencies:** 02 and 03, including runtime verification.
- **Acceptance criteria:**
  - Verify initialization, read-back and preference updates. Reject invalid input and distinguish
    missing profiles from denied access. Confirm the documented endpoints match controller mappings.
  - Demonstrate that two subjects cannot read or remove each other's items. Repeated additions
    and deletions must preserve the expected state.
  - Exercise concurrent initialization and watchlist insertion against PostgreSQL. Assert one row
    per unique key and verify the outcome of conflicting preference updates.
  - Verify Flyway on a fresh database and check applicable upgrade paths. Run the tests on an
    isolated PostgreSQL container without a development database. Record successful full verification
    on a reproducible checkout. See the [recommended repair order](PROJECT_STATE.md#before-starting-05).
- **Interview topics:** Why use a unique constraint with `ON CONFLICT`? Which lost updates can `@Version` detect?

## 05 - Market Data Service

- **Business objective:** Obtain consistent quotes for watched assets and future portfolio valuation.
- **Scope:** Select a provider, agree on asset identifiers and quote currencies, define a provider-independent
  contract, integrate the new module with Gateway, security, configuration and discovery.
- **Technical concepts:** HTTP clients, provider adapters, `BigDecimal`, `Instant`, timeouts, WireMock.
- **Dependencies:** **04 must be complete, including User Service stabilization.**
- **Acceptance criteria:** Demonstrate a protected quote request through Gateway. Return an asset identifier,
  price, currency and timestamp with defined semantics. Test unknown assets, invalid input, malformed
  responses, rate limits and provider timeouts using WireMock. Automated tests must make no live provider calls.
- **Interview topics:** How would you change providers without breaking clients? How do you distinguish an
  unknown asset from an unavailable provider?

## 06 - Caching & Resilience (Redis, Resilience4j)

- **Business objective:** Reduce provider traffic while keeping quote freshness and failures visible to callers.
- **Scope:** Cache quotes by asset and currency; set expiry, retry budgets and circuit breaker behavior.
  Define whether stale data is acceptable for each use case.
- **Technical concepts:** Redis, cache-aside, TTL, bounded retries with backoff, circuit breakers, time budgets.
- **Dependencies:** 05 and its provider failure contract.
- **Acceptance criteria:** Count provider calls on cache hits, misses and expiry. Test Redis unavailability,
  retry limits, circuit opening and recovery. Confirm clients can distinguish stale data from fresh quotes
  and that permanent errors do not trigger repeated requests.
- **Interview topics:** How do retry layers amplify outages? What distinguishes cache age from quote age?

## 07 - Portfolio Service

- **Business objective:** Show each user their holdings and current value in a chosen currency.
- **Scope:** Define the source of holdings, portfolio ownership and valuation rules. Decide which service
  owns authoritative balances before adding writes; document the transition to trading and later events.
- **Technical concepts:** Service boundaries, local persistence, batch quote retrieval, precision, rounding,
  consistency and remote calls outside database transactions.
- **Dependencies:** 03–04 for identity and ownership; 05–06 for quotes and freshness.
- **Acceptance criteria:** Record the data ownership decision. Verify isolation between users and deterministic
  totals for empty and multi-asset portfolios with fixed quotes. Define and test missing, stale and mixed-currency
  inputs. No service reads another service's tables.
- **Interview topics:** How do you prevent a remote call from holding database locks? Where should rounding occur?

## 08 - Paper Trading Service

- **Business objective:** Simulate purchases and sales without real funds or exchange access.
- **Scope:** Virtual cash, market orders, execution prices, trade history, idempotency and the effect of
  fills on holdings. Define how Portfolio Service learns about changes before Kafka is introduced.
- **Technical concepts:** Financial invariants, atomic updates, isolation levels, contention, idempotency keys.
- **Dependencies:** 05–06 for eligible quotes and 07 for balance ownership.
- **Acceptance criteria:** Reject insufficient funds, overselling and ineligible quotes. Verify that replaying
  an order cannot execute it twice. Under concurrent requests, assert nonnegative balances and reconcile cash,
  holdings and recorded fills. Persist the execution price and time for each fill.
- **Interview topics:** How would two simultaneous buys compete for the same cash? What happens after a client timeout?

## 09 - Event-Driven Architecture (Kafka, Outbox)

- **Business objective:** Deliver committed trade changes to interested services even when messaging is interrupted.
- **Scope:** Define event contracts, persist an outbox with the business change, publish to Kafka and
  process events idempotently. Specify retry, ordering and recovery policies.
- **Technical concepts:** Dual writes, transactional outbox, partition keys, at-least-once delivery, eventual consistency.
- **Dependencies:** 07–08 and the agreed ownership of financial state.
- **Acceptance criteria:** A rollback produces no publishable event. A committed event survives broker downtime
  and is delivered after recovery. Replaying a duplicate does not change the business result. Test consumer
  recovery and document how to reconcile a delayed portfolio view.
- **Interview topics:** Where can duplicates arise after publication? Which ordering guarantees does a partition provide?

## 10 - Notification Service

- **Business objective:** Notify users about relevant trades and price alerts according to their preferences.
- **Scope:** Define alert conditions, obtain preferences through an explicit contract, consume events and
  deliver email through a replaceable integration.
- **Technical concepts:** Idempotent consumers, delivery state, retry limits, duplicate suppression, data minimization.
- **Dependencies:** 04 for preferences, 05–06 for prices, 09 for event delivery.
- **Acceptance criteria:** Demonstrate opted-in delivery and suppression after opting out. Test a threshold crossing,
  duplicate events and transient delivery failures with a controlled mail fixture. Document how ambiguous
  delivery outcomes are handled.
- **Interview topics:** How can a consumer avoid duplicate effects? What if preferences change while a message is queued?

## 11 - React & TypeScript Frontend

- **Business objective:** Let a user follow the complete paper trading workflow from a browser.
- **Scope:** Sign-in, profile, watchlist, quotes, portfolio, order submission and trade history through Gateway.
- **Technical concepts:** React, TypeScript, OIDC with PKCE, CORS, token lifecycle and asynchronous UI state.
- **Dependencies:** 02–08 for the secured APIs; 09–10 for delayed updates and notification features.
- **Acceptance criteria:** Demonstrate login, watchlist editing, valuation, simulated order submission and
  history. Show expired-session, stale-price, rejected-order and pending-update states. Confirm business
  requests use Gateway and repeated submission cannot cause a second execution.
- **Interview topics:** Why is browser-side role checking insufficient? How should the UI represent eventual consistency?

## 12 - Observability

- **Business objective:** Diagnose slow requests, provider outages and delayed trade processing.
- **Scope:** Extend Actuator with relevant Micrometer metrics, Prometheus collection, Grafana dashboards,
  structured logs and OpenTelemetry tracing across HTTP and messaging.
- **Technical concepts:** Latency percentiles, trace propagation, metric cardinality, consumer lag and alert thresholds.
- **Dependencies:** 05–10 provide backend workflows; 11 provides a user journey to observe.
- **Acceptance criteria:** Trace a simulated order from Gateway to a downstream consumer. Demonstrate how
  a provider timeout and a delayed outbox record appear in telemetry. Verify that logs and traces exclude
  credentials and tokens, and keep user-specific identifiers out of metric labels.
- **Interview topics:** When would you use metrics, traces or logs? Why is unbounded cardinality expensive?

## 13 - CI/CD & Deployment

- **Business objective:** Make the portfolio reproducible for reviewers and safe to deploy and roll back.
- **Scope:** Automated verification, application images, environment configuration, secret handling,
  migration checks, deployment smoke tests and a recovery runbook.
- **Technical concepts:** CI quality gates, immutable artifacts, readiness, least privilege and schema compatibility.
- **Dependencies:** 01–12 for the integrated release; individual build checks can be automated earlier.
- **Acceptance criteria:** Build and test a clean checkout in CI with disposable dependencies. Prevent failed
  verification from producing a deployment. Deploy the same versioned artifacts to a clean environment,
  exercise authenticated requests, verify infrastructure access restrictions and rehearse a rollback
  compatible with the database schema.
- **Interview topics:** How do you roll back an application after a migration? How do readiness checks differ from liveness checks?
