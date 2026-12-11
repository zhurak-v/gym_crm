# Repositories (Ports)

Persistence interfaces required by `core`. They describe **what** data operations are needed; concrete
implementations live in [`infrastructure/repositories`](../../infrastructure/repositories/readme.md).

## Base contracts

Read and write operations are split into separate interfaces, so a consumer can depend only on what it needs.

```text
Repository<ID, E>
├── RepositoryReader<ID, E>
└── RepositoryWriter<ID, E>
```

### Repository

| Method | Description |
|--------|-------------|
| `idType()` | Class of the entity identifier. |
| `entityType()` | Class of the managed entity. |

### RepositoryReader

| Method | Description |
|--------|-------------|
| `find(id)` | Entity with the given id, or `Optional.empty()`. |
| `exists(id)` | `true` if an entity with the given id exists. |
| `findAll(pagination)` | Page of entities (see [`Pagination`](../models/pagination/readme.md)). |
| `findAll(pagination, sorter)` | Page of entities sorted by `sorter`; sorting is applied **before** paging. |
| `count()` | Total number of entities. |

### RepositoryWriter

| Method | Description | Errors |
|--------|-------------|--------|
| `save(entity)` | Stores a new entity and returns it. | `ConflictException` if the id already exists. |
| `update(entity)` | Replaces an existing entity and returns the new instance. | `NotFoundException` if the id does not exist. |
| `delete(id)` | Removes an entity and returns it. | `NotFoundException` if the id does not exist. |

Exceptions are described in [`models/exceptions`](../models/exceptions/readme.md).

## Entity repositories

All entity repositories use `Long` identifiers.

| Package | Reader | Writer |
|---------|--------|--------|
| [`account`](account/readme.md) | `AccountRepositoryReader<A>`, `EmailAccountRepositoryReader`, `PasswordAccountRepositoryReader`, `OAuthAccountRepositoryReader` | `EmailAccountRepositoryWriter`, `PasswordAccountRepositoryWriter`, `OAuthAccountRepositoryWriter` |
| [`user`](user/readme.md) | `UserRepositoryReader<U>` | `UserRepositoryWriter<U>` |
| [`employee`](employee/readme.md) | `EmployeeRepositoryReader<E>` | `EmployeeRepositoryWriter<E>` |
| [`trainee`](trainee/readme.md) | `TraineeRepositoryReader` | `TraineeRepositoryWriter` |
| [`trainer`](trainer/readme.md) | `TrainerRepositoryReader` | `TrainerRepositoryWriter` |
| [`training`](training/readme.md) | `TrainingRepositoryReader` | `TrainingRepositoryWriter` |
| [`membership_plan`](membership_plan/readme.md) | `MembershipPlanRepositoryReader<P>`, `LimitedMembershipPlanRepositoryReader` | `LimitedMembershipPlanRepositoryWriter` |
| [`permission`](permission/readme.md) | `PermissionRepositoryReader` | `PermissionRepositoryWriter` |
| [`profile`](profile/readme.md) | `ProfileRepositoryReader` | `ProfileRepositoryWriter` |
| [`role`](role/readme.md) | `RoleRepositoryReader` | `RoleRepositoryWriter` |

Generic readers/writers (`<A>`, `<U>`, `<E>`, `<P>`) follow the entity hierarchy: a reader typed with a base
entity (e.g. `UserRepositoryReader<User>`) also returns entities of its subtypes saved by subtype writers.

## Rules
- Ports depend only on `core` models.
- Services access data exclusively through these interfaces.
