# Entities

Base abstractions shared by all domain entities.

## Entity

```java
public interface Entity<ID extends Serializable> extends Identifiable<ID>, Auditable { }
```

Combines [`Identifiable`](../identifiable/readme.md) and [`Auditable`](../auditable/readme.md).

## AbstractEntity

Base implementation of `Entity`.

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `id` | `ID` | No | Unique identifier. |
| `createdAt` | `Instant` | No | Creation timestamp. |
| `updatedAt` | `Instant` | Yes | Last update timestamp; exposed as `Optional<Instant>`. |

### Constructors
- `AbstractEntity(id, createdAt, updatedAt)` — restore an existing entity.
- `AbstractEntity(id)` — create a new entity; `createdAt = Instant.now()`, `updatedAt = null`.

### Equality
- `equals` — two entities are equal if they are of the **same concrete class** and have equal `id`s.
- `hashCode` — based on `id` only.

## Conventions
- Accessors use record-style names (`name()`, not `getName()`).
- Setters return the newly assigned value.
- Collections are returned as unmodifiable views.
- Each entity provides two constructors: one for restoring persisted state and one for creating a new instance.

## Entity models
| Model | Description |
|-------|-------------|
| [User](user/readme.md) | Base system user with roles. |
| [Trainee](trainee/readme.md) | Gym client with a membership plan. |
| [Employee](employee/readme.md) | Gym staff member with salary and work periods. |
| [Trainer](trainer/readme.md) | Employee who conducts trainings. |
| [Profile](profile/readme.md) | Personal information of a user. |
| [Account](account/readme.md) | Mapped base class for user authentication methods (email, password, OAuth). |
| [Role](role/readme.md) | Named set of permissions. |
| [Permission](permission/readme.md) | Allowed action on a service. |
| [MembershipPlan](membership_plan/readme.md) | Subscription plan offered to trainees. |
| [Training](training/readme.md) | Session conducted by a trainer for a trainee. |
