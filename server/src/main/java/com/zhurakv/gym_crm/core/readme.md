# Core

Contains the domain model and business logic of the application, following the **Hexagonal Architecture (Ports and Adapters)** pattern.

`core` is the center of the application. It does not depend on `infrastructure` or any external adapter; instead, it defines the interfaces (ports) that other modules implement or use.

## Responsibilities

- **Models** — domain entities and shared abstractions describing the business state.
- **Services** — business logic and use cases exposed to external adapters.
- **Repositories (ports)** — persistence interfaces required by services and implemented in `infrastructure`.
- **Validation** — enforcement of domain invariants and business rules.

## Structure

```text
core
├── models
│   ├── auditable      — creation/update timestamp contract
│   ├── identifiable   — unique identifier contract
│   ├── entities       — domain entities and their base abstractions
│   ├── exceptions     — application exceptions with error codes
│   ├── pagination     — page request contract for repository reads
│   └── period         — date range used by other entities
└── repositories       — persistence ports (readers and writers per entity)
```

## Models

Domain objects describing the state of the system. Every entity implements [`Entity`](models/entities/readme.md), which combines [`Identifiable`](models/identifiable/readme.md) and [`Auditable`](models/auditable/readme.md), and usually extends `AbstractEntity<Long>`.

| Model | Description |
|-------|-------------|
| [User](models/entities/user/readme.md) | Base system user with roles. |
| [Trainee](models/entities/trainee/readme.md) | Gym client with a membership plan. |
| [Employee](models/entities/employee/readme.md) | Gym staff member with salary and work periods. |
| [Trainer](models/entities/trainer/readme.md) | Employee who conducts trainings. |
| [Profile](models/entities/profile/readme.md) | Personal information of a user. |
| [Account](models/entities/account/readme.md) | Authentication method of a user (email, password, OAuth). |
| [Role](models/entities/role/readme.md) | Named set of permissions. |
| [Permission](models/entities/permission/readme.md) | Allowed action on a service. |
| [MembershipPlan](models/entities/membership_plan/readme.md) | Subscription plan offered to trainees. |
| [Period](models/period/readme.md) | Date range with an optional end date. |

Models contain only domain state and behavior; they know nothing about persistence or transport.

## Services and Repositories

Services implement use cases (e.g. registering a trainee, assigning a trainer, recording a training). They operate on models and load/save them through **repository interfaces** declared in `core`.

- Repositories are **ports**: `core` defines *what* operations are needed, not *how* they are performed.
- Concrete repository implementations live in `infrastructure`.
- Services depend only on repository abstractions, which keeps business logic independent of storage and easy to test with mocks or in-memory implementations.
- Each entity has separate **reader** and **writer** ports; see [`repositories`](repositories/readme.md).
- Repository errors are reported with [`ConflictException`](models/exceptions/readme.md) and [`NotFoundException`](models/exceptions/readme.md); paging uses [`Pagination`](models/pagination/readme.md).

```text
       Adapters
          │  call
          ▼
       Services ──────► Models
          │  use
          ▼
     Repositories
        (Ports)
          ▲
          │  implement
     Infrastructure
```

## Rules

- `core` must not depend on `infrastructure` or adapters.
- Services access data only through repository interfaces.
- Business rules belong to models and services, not to adapters or infrastructure.
