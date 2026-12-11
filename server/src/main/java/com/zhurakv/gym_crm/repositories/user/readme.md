# User Repositories

Ports for [`User`](../../models/entities/user/readme.md) and its subtypes.

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `UserRepositoryReader<U extends User>` | `RepositoryReader<Long, U>` | — |
| `UserRepositoryWriter<U extends User>` | `RepositoryWriter<Long, U>` | — |

Base ports for [`employee`](../employee/readme.md) and [`trainee`](../trainee/readme.md) repositories.
