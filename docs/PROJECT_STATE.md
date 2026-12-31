# Project state

**Current work: 04 — User Service Development (stabilization).** Keep **05 — Market Data
Service** on hold until the [entry conditions](#before-starting-05) are met.

Snapshot: 2026-12-31, working tree based on `b743833`. This is a source review, including
uncommitted test changes. No build, test run or running environment was verified during this
review. Check `git status` before relying on this snapshot in a different checkout.

## Milestones

Status follows the [roadmap criteria](ROADMAP.md). `COMPLETED` requires evidence for all criteria;
`IN_PROGRESS` includes implemented work awaiting verification; `PLANNED` means work has not
started; `BLOCKED` records a specific impediment to ongoing work.

| Stage | Status | Evidence or remaining work |
|---|---|---|
| 01 — Project Initialization | COMPLETED | Root and child POMs, Java 21, managed versions and both wrapper scripts are present. This is a structural milestone. |
| 02 — User Service & API Gateway | IN_PROGRESS | Route, registry and config clients exist. Verify discovery, forwarding and startup together. |
| 03 — Security & Identity Management | IN_PROGRESS | Both resource servers and method security exist. Verify the manual realm and real token validation. |
| 04 — User Service Development | IN_PROGRESS | Core API and persistence exist. Test isolation, failure paths, concurrency and build verification remain open. |
| 05 — Market Data Service | PLANNED | Only `market-data-service/.gitkeep` exists locally. No Maven module, route, provider client or quote API. |
| 06–13 | PLANNED | No Redis/resilience integration, portfolios, simulated orders, Kafka/outbox, notifications, frontend, monitoring stack or deployment pipeline. Actuator exposes basic health/info only. |

The [Maven reactor](../pom.xml) contains `api-gateway`, `user-service`, `config-server` and
`discovery-server`. See [Architecture](ARCHITECTURE.md) for responsibilities, profiles and ports.

## Business API

[UserController](../user-service/src/main/java/com/crypto/user/controller/UserController.java)
defines seven mappings. Use `http://localhost:8080` with a bearer token. `/me` requires `USER`
or `ADMIN`. Initialize the profile before reading or changing it.

| Method | Path | Behavior |
|---|---|---|
| POST | `/api/users/me` | Create once or return existing profile; defaults are USD and email notifications off. |
| GET | `/api/users/me` | Read the caller's profile. |
| PUT | `/api/users/me/preferences` | Set both `preferredCurrency` (`USD`, `EUR`, `PLN`) and `emailNotificationsEnabled`. |
| GET | `/api/users/me/watchlist` | List the caller's entries by ascending asset ID. |
| PUT | `/api/users/me/watchlist/{assetId}` | Insert if absent; return `204`. |
| DELETE | `/api/users/me/watchlist/{assetId}` | Remove if present; return `204`. |
| GET | `/api/users/admin/status` | Check `ADMIN` access. |

Asset IDs must match `[a-z0-9][a-z0-9-]{0,99}`. Watchlists store identifiers only.
The email preference stores a flag; no email is sent.

## Database migrations

The [actual migration directory](../user-service/src/main/resources/db/migration/user-service/src/main/resources/db/migration/)
is nested twice. Preserve applied SQL and use new migrations for schema changes.

| Migration | Effect |
|---|---|
| `V1__create_users_table.sql` | Create `users` with UUID, required unique email and creation timestamp. |
| `V2__extend_users_table.sql` | Add unique required subject, username, currency constraint, preferences and version; make email optional and remove its uniqueness constraint. |
| `V3__create_watchlist_items_table.sql` | Create watchlist items with owner foreign key, cascade delete and unique owner/asset pair. |

## Tests and verification

The working tree contains nine test methods, all in User Service. **Execution status: unverified.**

- [KeycloakRoleConverterTest](../user-service/src/test/java/com/crypto/user/security/KeycloakRoleConverterTest.java):
  three unit tests for role mapping, missing realm access and scope preservation.
- [UserServiceApplicationTests](../user-service/src/test/java/com/crypto/user/UserServiceApplicationTests.java):
  six HTTP tests for missing credentials, admin denial and access, repeated initialization,
  preference persistence and watchlist isolation. The decoder is mocked.
- No automated Gateway, Config Server or Eureka tests were found. See
  [testing architecture](ARCHITECTURE.md#testing-architecture) for what the fixture bypasses.

### Prerequisites and commands

Use JDK 21 and the Maven Wrapper at the repository root. Docker must be available for
Testcontainers. **Check test database isolation first** (P1 below), particularly on a clean
checkout of `b743833`. The intended integration suite needs neither Compose nor a live Keycloak.

| Purpose | Linux/macOS | Windows PowerShell |
|---|---|---|
| Role converter only | `sh mvnw -pl user-service -Dtest=KeycloakRoleConverterTest test` | `.\mvnw.cmd -pl user-service -Dtest=KeycloakRoleConverterTest test` |
| All tests, including HTTP tests | `sh mvnw test` | `.\mvnw.cmd test` |
| User Service verification | `sh mvnw -pl user-service -am verify` | `.\mvnw.cmd -pl user-service -am verify` |
| Full verification | `sh mvnw clean verify` | `.\mvnw.cmd clean verify` |

For a manual smoke test, configure local credentials privately, run `docker compose up -d`,
and follow the [Keycloak setup](../README.md#3-configure-keycloak). Start `discovery-server`,
`config-server`, `user-service`, then `api-gateway` in separate terminals with
`sh mvnw -pl <module> spring-boot:run` or `.\mvnw.cmd -pl <module> spring-boot:run`.
Use an OIDC client such as Postman to exercise the API through Gateway.

## Issues and repair order

P0 requires immediate security triage. P1 affects the stabilization work. P2 is follow-up
debt. The priorities describe urgency, not proof that a runtime failure occurred.

### Confirmed in source or Git

| Priority | Finding | Recommended action |
|---|---|---|
| P0 | `.env` was previously tracked and removed in `4462cf0`. Its contents were not inspected. | Establish credential exposure with the owner; see verification below. |
| P1 | At `b743833` the test profile points to the development database by default. The working tree adds PostgreSQL Testcontainers, but the staged `TestDatabaseConfiguration` is an empty class. | Review the fixture, test profile and test imports together before running database tests or sharing the changes. |
| P1 | README lists `GET /api/users/status`, which has no mapping. The local missing-token test targets it; a filter may return `401` before routing. | Test an existing protected path such as `/api/users/me` and align the endpoint list. |
| P1 | The migration path repeats `user-service/src/main/resources/db/migration`. Git history includes formatting edits to V1 and V3. | Check migration history before relocating files. Preserve names and contents, then validate fresh and existing databases. |
| P1 | Missing tests include invalid input, uninitialized profiles, duplicate additions, deletion ownership, concurrent inserts and optimistic locking. | Add focused HTTP and PostgreSQL tests, including assertions on persisted state. |
| P2 | README calls routing dynamic, describes PKCE as a feature and assumes Testcontainers. The route is explicit, realm setup is manual and the fixture is local to this working tree. | Clarify setup and verification boundaries when updating README. |
| P2 | Git records `mvnw` as `100644`; LF/CRLF differences obscure changes. | Use `sh mvnw` for now; address executable mode and repository-wide line endings separately. |
| P2 | Config Server and Eureka have no explicit access control. Profile identity fields are copied only at initialization. | Review deployment access boundaries and decide how identity changes should propagate. |

### Requires verification

| Priority | Open question | Evidence needed |
|---|---|---|
| P0 | Were any previously tracked credentials real or reused? | Obtain owner confirmation without printing secrets. Rotate any credentials that may have been exposed. |
| P1 | Is the test database isolated in a reproducible checkout? | Confirm active Testcontainers connection details target a disposable PostgreSQL instance; run without a development database. |
| P1 | Can Flyway initialize a fresh database and validate an existing schema? | Check applied checksums on a safe copy. V2 adds a required subject without a backfill; determine whether any populated V1 database needs an upgrade plan. |
| P1 | Do the infrastructure and security flows work together? | Check config loading, Eureka registration, bearer forwarding, valid access, invalid issuer/audience/expiry and role denial with real validation enabled. |

### Before starting 05

1. **Next task:** resolve the P0 credential question, then verify the complete User Service
   Testcontainers setup independently of the development database.
2. Establish the migration baseline before moving files. Correct the missing-token test
   and endpoint documentation, then cover the P1 failure, ownership and concurrency cases.
3. Verify the 02–03 runtime flows and complete the [04 acceptance criteria](ROADMAP.md#04---user-service-development).
   Run full `clean verify` on a reproducible checkout. Record the revision, commands, results,
   skipped tests and remaining risks here.
4. Start 05 only after User Service stabilization is complete. A placeholder directory or
   a successful compilation alone is insufficient.
