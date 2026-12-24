# Gym CRM

## About

Gym CRM is a gym management system that organizes interactions between trainers and trainees: registration, profiles, trainer assignment, training sessions and their history.

The system supports two user roles:

- **Trainer** — manages their profile, views assigned trainees and conducted trainings.
- **Trainee** — manages their profile, selects trainers and tracks personal training activity.

The main resources exposed by the API are **Trainers**, **Trainees** and **Trainings**.

## Tech stack

Java 21, Spring Boot 4 (Spring Framework 7: MVC, Validation, AOP), Spring Boot Actuator, Hibernate / JPA, PostgreSQL, Liquibase, embedded Tomcat, OpenAPI (Swagger UI), JUnit 5 and Mockito.

## Requirements

- JDK 21
- Maven 3.9+
- Docker and Docker Compose (only for running the full stack in containers)

## Profiles

The application runs with one environment profile. The default is `local`, so `mvn spring-boot:run` works without extra flags once the database is running. Select another profile with `SPRING_PROFILES_ACTIVE`.

| Profile | Purpose | Defaults | Notes |
|---------|---------|----------|-------|
| `local` | Developer machine | Host `localhost`, port `5432`, database `core_db`, development JWT secret | SQL and debug logging. Credentials must be provided. |
| `development` | Shared development environment | None | Debug logging. Used by docker compose. |
| `staging` | Pre-production, production-like | None | Info logging. |
| `production` | Production | None | Every variable is required. Startup fails if one is missing. SQL logging off. |
| `test` | Integration tests | Host `localhost` | Used by `mvn test -Pintegration`. |

Examples:

```shell
mvn spring-boot:run                                   # local (default)
SPRING_PROFILES_ACTIVE=staging java -jar target/core-service-1.0-SNAPSHOT.jar
```

The Docker image runs with `production` by default. Docker compose runs with `development` unless `SPRING_PROFILES_ACTIVE` is set.

### Local database

```shell
docker compose --env-file core-service/env/.env.local -f core-service/docker/docker-compose-infrastructure.yml up -d
export POSTGRES_USER=<user from core-service/env/.env.local>
export POSTGRES_PASSWORD=<password from core-service/env/.env.local>
cd core-service && mvn spring-boot:run
```

## Configuration

Settings are read from environment variables. Local values live in two env files:

| File | Variables | Used by |
|------|-----------|---------|
| `core-service/env/.env.local` | `POSTGRES_HOST`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `JWT_SECRET` | Core service and its database |
| `env/.env.local` | `PGADMIN_EMAIL`, `PGADMIN_PASSWORD` | pgAdmin |

The values in these files are local defaults and are committed to the repository. Replace them before using the project anywhere beyond your machine.

Other settings are in `core-service/src/main/resources/application.yml` (standard Spring Boot configuration). Seeding of sample data is disabled by default (`app.seed.enabled: false`). The HTTP port is 8080.

## How to run

**Full stack in Docker** (PostgreSQL, pgAdmin and the core service):

```shell
./scripts/build-and-run.sh
```

After startup:

- API: http://localhost:8080/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- pgAdmin: http://localhost:5050
- PostgreSQL: localhost:5432

**Core service without Docker** (see [Local database](#local-database) above):

```shell
cd core-service
mvn spring-boot:run
```

or build the executable jar and run it:

```shell
cd core-service
mvn clean package
java -jar target/core-service-1.0-SNAPSHOT.jar
```

Liquibase applies the schema automatically on startup.

## Actuator

Operational endpoints are provided by Spring Boot Actuator. Only `health` and `info` are exposed over HTTP, and the health details are hidden:

- `GET /actuator/health` — `UP` or `DOWN`; reflects the database connection as well.
- `GET /actuator/info` — build information (name, version) from the generated build metadata.

The actuator endpoints are not protected by authentication, so do not expose more endpoints without adding protection first.

## How to test

```shell
cd core-service
mvn test
```

Tests use JUnit 5 and Mockito. Unit tests and repository tests do not need a database: repository tests use the in-memory implementations and mocked JPA criteria queries.

Integration tests start the full Spring context and need a reachable PostgreSQL configured through the `POSTGRES_*` variables. They are tagged `integration` and are skipped by default:

```shell
cd core-service
mvn test -Pintegration
```

## API

All business endpoints are versioned under `/v1` (for example `/v1/trainers`, `/v1/trainees`, `/v1/trainings`, `/v1/auth`, `/v1/users`). The OpenAPI description is served at `/v3/api-docs` and rendered by Swagger UI at `/swagger-ui.html`.

## Project structure

```text
core-service/src/main/java/com/zhurakv/gym_crm/
├── controllers/        REST controllers (HTTP only: routes, status codes, cookies)
│   ├── dto/            API request and response DTOs
│   ├── common/         shared HTTP helpers and validation
│   ├── security/       authentication and authorization (@Authorize, @CurrentUser)
│   └── error/, logging/, openapi/, well_known/
├── facades/            controller-facing layer: maps API DTOs to domain DTOs and calls services
├── services/           business logic; works with domain DTOs and repository ports only
├── repositories/       repository ports plus JPA, in-memory and seeder implementations
├── models/             entities, domain DTOs, exceptions
└── configurations/     Spring configuration
```

Request flow: `Controller → Facade → Service → Repository`. Controllers call only facades, and services never see API DTOs.

### Non-obvious folders

- **`docker/`** — compose files. `docker/docker-compose.yml` is the entry point: it starts pgAdmin from `docker/docker-compose-infrastructure.yml` and includes `core-service/docker/docker-compose.yml`, which starts PostgreSQL and the core service. Run the stack only through the root file. Do not start `core-service/docker/docker-compose.yml` separately alongside it, because both define the database.
- **`core-service/docker/`** — `core-service.dockerfile` builds the service image (Maven build, then a JRE 21 runtime image).
- **`scripts/`** — `build-and-run.sh` runs `docker compose -f docker/docker-compose.yml up --build -d`. Use it as the single command to start everything.
- **`env/`** and **`core-service/env/`** — environment files described in [Configuration](#configuration).
- **`core-service/src/main/resources/db/changelog/`** — Liquibase changelogs. `db.changelog-master.yaml` runs `migrations/` (schema, `000`–`005`) first and then `seeds/` (sample data, `006`–`010`). Applied changesets must not be edited. If a local database was created before the `audiences` removal, its checksums no longer match; recreate it with `docker compose -f docker/docker-compose.yml down -v` and start the stack again.
- **`core-service/src/main/resources/seed/`** — JSON seed data loaded by the seeding mechanism when `app.seed.enabled` is `true`.
- **`docs/`** — project context for contributors ([project-context.md](docs/project-context.md)) and coding standards ([coding-standarts.md](docs/coding-standarts.md)).

## Documentation

- [Project context](docs/project-context.md) — purpose, core capabilities and working rules.
- [Coding standards](docs/coding-standarts.md) — conventions for code, tests, logging and error handling.
- OpenAPI: `/v3/api-docs` and `/swagger-ui.html` on a running instance.
