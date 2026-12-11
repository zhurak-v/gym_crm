# Auditable

Contract for domain objects that track creation and modification timestamps.

## Definition

| Member | Return type | Description |
|--------|-------------|-------------|
| `createdAt()` | `Instant` | Moment the object was created. Never `null`. |
| `updatedAt()` | `Optional<Instant>` | Moment of the last update; empty if the object was never updated. |
| `setUpdatedAt(Instant)` | `Instant` | Sets the last update timestamp and returns the new value. |

## Usage
- Extended by [`Entity`](../entities/readme.md).
- Default implementation is provided by `AbstractEntity`, which sets `createdAt` to `Instant.now()` when no timestamp is supplied.
