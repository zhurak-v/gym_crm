# Infrastructure

Contains concrete implementations of interfaces defined in the `core` module, following the **Hexagonal Architecture (Ports and Adapters)** pattern.

Responsible for the technical side of the application: bootstrapping, configuration, data persistence, external integrations and communication with infrastructure components. Business rules do not belong here.

## Responsibilities

- **Bootstrapping** — creating and starting the Spring application context.
- **Configuration** — application, logging and other infrastructure-specific settings.
- **Persistence** — repository implementations of the ports declared in `core`.
- **External integrations** — communication with third-party services and APIs.
- **Adapters** — implementations of interfaces (ports) defined in `core`.

## Structure

```text
infrastructure
├── configurations
│   ├── application   — Spring context configuration
│   └── logging       — programmatic Logback configuration
└── services
    └── application   — application startup and lifecycle
```

## Configurations

### ApplicationConfiguration

Root Spring configuration class.

| Annotation | Value | Description |
|------------|-------|-------------|
| `@Configuration` | — | Marks the class as a source of bean definitions. |
| `@ComponentScan` | `com.zhurakv.gym_crm` | Registers components from all application modules (`core` and `infrastructure`). |

### LoggingConfiguration

Configures Logback programmatically instead of using an XML file.

| Setting | Value |
|---------|-------|
| Appender | `ConsoleAppender` named `CONSOLE` |
| Pattern | `%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n` |
| Root level | `INFO` |
| `org.springframework` level | `INFO` |

- Lazily initialized singleton (holder idiom); the class is `final` with a private constructor.
- `configure()` is idempotent and thread-safe — repeated calls are ignored (`AtomicBoolean`).
- Resets the existing `LoggerContext` before applying settings.

## Services

### ApplicationRunner

Entry point of the application lifecycle, invoked from `GymCRMApplication.main`.

```java
ApplicationRunner.run(args);
```

`run(args)`:
1. Ensures only one run is active at a time; otherwise throws `IllegalStateException` (`"Application is already running"`).
2. Creates an `AnnotationConfigApplicationContext` from `ApplicationConfiguration`.
3. Configures logging via `LoggingConfiguration.configure()`.
4. Registers a JVM shutdown hook and starts the context.
5. Closes the context and resets the running flag when finished.

- Lazily initialized singleton (holder idiom) with a private constructor.

## Resources

| File | Description |
|------|-------------|
| `application.yml` | Application properties (`spring.application.name: gym-crm`). |

## Architecture

External adapters (HTTP, gRPC, Console) handle communication with the application and invoke services exposed by `core`. Core services contain business logic and depend on abstractions (repositories), while `infrastructure` provides their concrete implementations.

```text
       Adapters
          │  call
          ▼
    Core Services ─────► Models
          │  use
          ▼
    Core Interfaces
        (Ports)
          ▲
          │  implement
     Infrastructure
    (Implementations)
```

## Rules

- `infrastructure` may depend on `core`; `core` must never depend on `infrastructure`.
- Repository implementations must implement interfaces declared in `core`.
- No business logic — only technical concerns (persistence, configuration, integrations).
- Framework- and library-specific code (Spring, Logback, database drivers) is kept here.
