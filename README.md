# ZeroPlate

ZeroPlate is a college dining meal-demand management system. Students vote
whether they plan to eat a scheduled meal; managers manage meals, review
forecasts, record attendance and consumption, and use that information to
support meal planning and reduce avoidable food waste.

## Features

- Student registration, login and role-aware access.
- Student meal browsing and deadline-limited YES/NO voting.
- Manager meal creation, editing and cancellation.
- Manager attendance and prepared/leftover consumption records.
- Demand forecasts based on votes and available historical records.
- Light/dark and date-based seasonal presentation.
- Authenticated password changes with revocation of existing JWTs.

Administrator accounts can authenticate, but administrator management screens
are not currently implemented.

## Technology

- Frontend: Vanilla HTML, CSS and JavaScript.
- Backend: Java 21, Spring Boot, Spring Security and Spring Data JPA.
- Database: PostgreSQL.
- Authentication: signed JWT Bearer tokens.
- Database migrations: Flyway for production deployments.

## Prerequisites

- Java 21.
- PostgreSQL.
- Node.js (for the frontend test suite).
- A browser and a static file server for local frontend use.

The backend Maven wrapper is included; a separate Maven installation is not
required.

## Local setup

### 1. Create a development database

Create a PostgreSQL database named `zeroplate_db` and a database user with
permissions to create and update tables. Keep development credentials local.

Create `BACKEND/src/main/resources/application-local.properties` (this path is
git-ignored and excluded from the packaged application) with local settings:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/zeroplate_db
spring.datasource.username=<local database user>
spring.datasource.password=<local database password>
spring.jpa.hibernate.ddl-auto=update
app.jwt.secret=<random local secret of at least 32 UTF-8 bytes>
```

Do not commit this file or reuse its values in production. For local startup,
Spring uses this file while running from the `BACKEND` directory. Local schema
updates are managed by Hibernate; production uses versioned Flyway migrations.

### 2. Start the backend

```sh
cd BACKEND
./mvnw spring-boot:run
```

The default backend port is `8080`. `SERVER_PORT` can override it.

### 3. Start the frontend

In another terminal:

```sh
cd FRONTEND
python3 -m http.server 5500
```

Open `http://localhost:5500`. The development API URL uses the frontend
hostname with backend port `8080`. The local CORS allowlist includes the
standard localhost frontend origins. To test from another device on a trusted
local network, set `CORS_ALLOWED_ORIGINS` to the exact frontend origin(s); do
not add a wildcard or commit a device/network address.

## Configuration

The frontend API base URL is public configuration, not a secret. For production
deployment, set the `zeroplate-api-base-url` meta tag in `FRONTEND/index.html`
to the API base URL (prefer `/api` behind a same-origin reverse proxy). If it is
empty, the frontend uses its development default on port `8080`.

The backend's `prod` Spring profile requires:

| Environment variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Set to `prod` to enable production settings and migrations. |
| `DATABASE_URL` | PostgreSQL JDBC URL. Configure TLS/SSL according to the database provider. |
| `DATABASE_USERNAME` | Production database user with only the required application privileges. |
| `DATABASE_PASSWORD` | Production database credential. |
| `JWT_SECRET` | Unique, randomly generated signing secret with at least 32 UTF-8 bytes. |
| `CORS_ALLOWED_ORIGINS` | Comma-separated exact HTTPS frontend origins; wildcards and HTTP origins are rejected in production. |
| `SERVER_PORT` | Optional server port; defaults to `8080`. |
| `JWT_EXPIRATION_MS` | Optional access-token lifetime in milliseconds; production defaults to one hour. |

Never put production credentials in source files, frontend assets, README
examples, or logs. Terminate public HTTPS at a trusted reverse proxy/load
balancer and restrict direct access to the application port.

## Database migrations

Production starts with `spring.jpa.hibernate.ddl-auto=validate` and applies
versioned Flyway migrations. A new empty database is initialized by
`V1__initial_schema.sql` and `V2__add_user_token_version.sql`. The application
does not automatically baseline a non-empty schema.

For an existing database, take a verified backup, compare its schema to the
initial migration, and have the deployment owner explicitly baseline Flyway at
version 1 only after confirming the schema matches. The next migration adds
`token_version`, which is required for password-change JWT revocation. Do not
enable automatic baselining or run migrations against production without the
usual backup and release approval.

## Production deployment outline

1. Provision PostgreSQL and a reviewed schema migration/backup procedure.
2. Set the required environment variables and activate the `prod` profile.
3. Configure the frontend API-base meta tag and serve the frontend over HTTPS.
   Prefer routing `/api` through the same HTTPS origin to the backend. Configure
   and validate the hosting layer's content-security and other security headers
   against the actual frontend and API origins.
4. Restrict CORS to the actual frontend origins and restrict network access to
   PostgreSQL and the backend.
5. Build and verify the backend, deploy the immutable JAR, and monitor startup,
   migration and health-check results.

No container, cloud-provider, TLS certificate or hosting-provider
configuration is included in this repository; select and review those
deployment details for the target environment.

## Tests

Run backend tests from `BACKEND`:

```sh
./mvnw clean verify
```

Backend integration tests use the separate `zeroplate_test_db` test profile
with schema cleanup enabled. Never point that profile at a development or
production database. `TEST_DATABASE_USERNAME` and
`TEST_DATABASE_PASSWORD` can override the local PostgreSQL test credentials.
Integration tests generate an ephemeral signing key at runtime.

Run frontend validation from the project root:

```sh
node --check FRONTEND/js/app.js
node --check FRONTEND/js/student-voting.js
node --check FRONTEND/js/password-change.js
node --test FRONTEND/tests/*.test.js
git diff --check
```

## Project limitations

- The application has no administrator management UI.
- There is no password-reset/email flow or JWT refresh endpoint.
- The browser stores bearer JWTs in `localStorage`; any successful same-origin
  script injection could expose a token. Treat XSS prevention and a restrictive,
  tested Content Security Policy as production requirements. A move to
  `HttpOnly` cookies would require a deliberate authentication and CSRF design.
- Forecasting depends on available votes and recorded historical data; it is
  not a machine-learning prediction or a measure of forecast accuracy.
- Production hosting, TLS, backups, monitoring and existing-database Flyway
  baselining require deployment-specific decisions and operational validation.

ZeroPlate is an academic project. Its food-waste reduction impact must be
validated through responsible real-world deployment and measurement.
