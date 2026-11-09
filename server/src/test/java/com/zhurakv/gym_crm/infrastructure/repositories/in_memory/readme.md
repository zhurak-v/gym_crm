# In-Memory Repository Tests

JUnit 5 tests for the [in-memory repositories](../../../../../../../../main/java/com/zhurakv/gym_crm/infrastructure/repositories/in_memory/readme.md).

## Test infrastructure

| Class | Purpose |
|-------|---------|
| `InMemoryRepositoryTestSupport` | Base class. Clears all global in-memory storages before and after each test (storages are static and shared by every repository instance). Provides `page(offset, length)` and `all()` pagination helpers. |
| `InMemoryRepositoryReaderContract<ID, E>` | Reusable tests for `RepositoryReader`: types, `find`, `exists`, `count`, `findAll` write order, pagination and sorting. |
| `InMemoryRepositoryWriterContract<ID, E>` | Reusable tests for `RepositoryWriter`: `save`/`update`/`delete`, `ConflictException`/`NotFoundException` (code and message), write order after update and parent storage synchronization (`parentReaders()`). |
| `EntityFixtures` | Factory methods for valid test entities. |
| `InMemoryRepositoryTest` | Tests `Storage` map semantics (null handling, write order, unmodifiable views) and storage sharing. |

The parent test package also contains `AbstractRepositoryTest`.

## Per-repository tests

Every package (`account`, `employee`, `membership_plan`, `permission`, `profile`, `role`, `trainee`, `trainer`,
`training`, `user`) contains `*ReaderTest` / `*WriterTest` classes that extend the contracts and add tests for
repository-specific queries (e.g. `findByProviderId`, `findBySpecializationsAndAudiences`, `findFreeTrainers`,
`findByPermissions`, `findByTrainee`).

## Test structure (Arrange–Act–Assert)

Every test is split into `// Arrange`, `// Act` and `// Assert` sections:

- **Arrange** prepares the state (fixtures, persisted entities). Omitted when the test relies only on the empty
  storage guaranteed by `InMemoryRepositoryTestSupport`.
- **Act** performs exactly one operation under test and keeps its result in a local variable. Several read-only
  queries may share one Act section only when they verify the same expected outcome for different inputs.
  For failures, `assertThrows` is the Act step: it invokes the operation and captures the exception.
- **Assert** checks the captured result and the resulting repository state.

A scenario that needs several state-changing steps (e.g. "put, then put again") is split into separate tests.
Test names describe the expected behavior and the condition, e.g. `findReturnsEmptyWhenIdIsMissing`.

## Adding a test for a new repository

1. Extend `InMemoryRepositoryReaderContract` and/or `InMemoryRepositoryWriterContract`.
2. Implement `reader()`/`writer()`, `expectedEntityType()`, `newEntity(id)` (and `persist(entity)` for readers).
3. Override `parentReaders()` if the writer also writes to parent-type storages.
4. Add tests for custom query methods.

## Running

```shell
mvn test
```
