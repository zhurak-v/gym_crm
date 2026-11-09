# In-Memory Repositories

Thread-safe, process-local implementations of the [repository ports](../../../core/repositories/readme.md).
Data is lost when the application stops.

## Base classes

```text
AbstractRepository<ID, E>
└── InMemoryRepository<ID, E>         — access to shared storages
    ├── InMemoryRepositoryReader<ID, E> — implements RepositoryReader
    └── InMemoryRepositoryWriter<ID, E> — implements RepositoryWriter
```

### InMemoryRepository

- Holds a global `StorageProvider` with **one `Storage` per entity type**. Every repository instance working with
  the same entity type shares the same storage (e.g. a reader and a writer of `Permission`).
- `storage()` — storage of the repository's own entity type.
- `storage(Class)` — storage of another entity type (used to keep parent-type storages in sync).

### Storage

`Map<ID, E>` implementation backed by `ConcurrentHashMap`.

- Rejects `null` keys and values (`NullPointerException`).
- Keeps **write order**: each `put`/`replace` assigns the entry a new position, so a rewritten entry moves to
  the end. `keySet()`, `values()` and `entrySet()` return unmodifiable snapshots in that order.
- Atomic per key (all mutations go through `compute`/`computeIfPresent`).

### InMemoryRepositoryReader

| Method | Behavior |
|--------|----------|
| `find`, `exists`, `count` | Direct storage lookups. |
| `findAll(pagination)` | Entities in write order, then `offset`/`length` applied. |
| `findAll(pagination, sorter)` | Entities sorted by `sorter`, then `offset`/`length` applied. |

### InMemoryRepositoryWriter

| Method | Behavior |
|--------|----------|
| `save` | `ConflictException` if the id exists; otherwise stores the entity. |
| `update` | `NotFoundException` if the id is missing; otherwise replaces the entity (moves it to the end of write order). |
| `delete` | `NotFoundException` if the id is missing; otherwise removes and returns the entity. |

Error message format: `"<EntitySimpleName> with id '<id>' already exists|does not exist"`. Rejected writes are
logged at `WARN` level. Helpers `requireUnique`, `requireExists` and `put` are available to subclasses.

## Entity hierarchy synchronization

Writers of subtype entities also write to the storages of their parent types, so base-type readers see
subtype entities. Uniqueness/existence is checked against the writer's **own** storage only.

| Writer | Also writes to |
|--------|----------------|
| `InMemoryTraineeRepositoryWriter` | `User` |
| `InMemoryEmployeeRepositoryWriter<E>` | `User` |
| `InMemoryTrainerRepositoryWriter` | `Employee`, `User` |
| `InMemoryEmailAccountRepositoryWriter`, `InMemoryPasswordAccountRepositoryWriter`, `InMemoryOAuthAccountRepositoryWriter` | `Account` |
| `InMemoryLimitedMembershipPlanRepositoryWriter` | `MembershipPlan` |

## Packages

| Package | Implementations |
|---------|-----------------|
| [`account`](account/readme.md) | Account readers and writers. |
| [`user`](user/readme.md) | Generic user reader/writer. |
| [`employee`](employee/readme.md) | Generic employee reader/writer. |
| [`trainee`](trainee/readme.md) | Trainee reader/writer. |
| [`trainer`](trainer/readme.md) | Trainer reader/writer. |
| [`training`](training/readme.md) | Training reader/writer. |
| [`membership_plan`](membership_plan/readme.md) | Membership plan readers and limited plan writer. |
| [`permission`](permission/readme.md) | Permission reader/writer. |
| [`profile`](profile/readme.md) | Profile reader/writer. |
| [`role`](role/readme.md) | Role reader/writer. |

Generic implementations (`user`, `employee`, `account`, `membership_plan`) are registered as Spring beans in
[`configurations/repositories/in_memory`](../../configurations/repositories/in_memory/readme.md);
the others are annotated with `@Service`.

## Tests

See the [in-memory tests readme](../../../../../../../../test/java/com/zhurakv/gym_crm/infrastructure/repositories/in_memory/readme.md).
