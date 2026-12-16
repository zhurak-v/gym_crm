# User

Base entity representing a person registered in Gym CRM. Specialized by
[`Trainee`](../trainee/readme.md) and [`Employee`](../employee/readme.md).

`User` is a **mapped superclass** providing common state and mapping inherited by `Trainee` and `Employee`. Unlike an abstract mapped superclass, `User` can also be instantiated directly.

**Extends:** `AbstractEntity<Long>`

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `status` | `UserStatus` | Yes | Current status of the user. |
| `roles` | `Set<Role>` | No | Roles assigned to the user; returned as an unmodifiable set. |

## Enums

**UserStatus:** `ACTIVE`, `SUSPENDED`, `BANNED`

**Role:** `TRAINEE`, `TRAINER`, `ADMIN`

## Relationships

- `User` → many [`Role`](../role/readme.md)
- [`Profile`](../profile/readme.md) → one `User` (personal information)
- [`Account`](../account/readme.md) → one `User`; a user may have many accounts (authentication methods)

## Hierarchy

```text
User
├── Trainee
└── Employee
    └── Trainer
```
