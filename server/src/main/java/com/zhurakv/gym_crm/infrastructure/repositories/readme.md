# Repositories (Adapters)

Implementations of the persistence ports declared in [`core/repositories`](../../core/repositories/readme.md).

## Structure

```text
repositories
├── AbstractRepository   — base class storing id/entity types
└── in_memory            — thread-safe in-memory implementations
```

## AbstractRepository

Base implementation of `Repository<ID, E>`. Stores the `idType` and `entityType` passed to its constructor and
exposes them through `idType()` / `entityType()`.

## Implementations

| Package | Description |
|---------|-------------|
| [`in_memory`](in_memory/readme.md) | Stores entities in process memory; used until a persistent storage is introduced. |

## Tests

Tests mirror this package under `src/test/java/com/zhurakv/gym_crm/infrastructure/repositories`;
see the [in-memory tests readme](../../../../../../../test/java/com/zhurakv/gym_crm/infrastructure/repositories/in_memory/readme.md).
