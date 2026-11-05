# Profile

Personal information of a [`User`](../user/readme.md).

**Extends:** `AbstractEntity<Long>`

## Fields

| Field | Type | Mutable | Optional | Description |
|-------|------|---------|----------|-------------|
| `user` | `User` | No | No | Owner of the profile. |
| `firstName` | `String` | Yes | Yes | First name. |
| `lastName` | `String` | Yes | Yes | Last name. |
| `biography` | `String` | Yes | Yes | Short description about the user. |
| `birthDate` | `LocalDate` | Yes | Yes | Date of birth. |
| `avatarUrl` | `String` | Yes | Yes | URL of the profile picture. |
| `address` | `String` | Yes | Yes | Postal address. |

Optional fields are exposed as `Optional<T>`; setters accept and return the raw value.

## Relationships
- `Profile` → one [`User`](../user/readme.md)
