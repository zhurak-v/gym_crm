# In-Memory User Repositories

Implementations of the [user ports](../../../../core/repositories/user/readme.md).

| Class | Implements | Spring bean |
|-------|------------|-------------|
| `InMemoryUserRepositoryReader<U extends User>` | `UserRepositoryReader<U>` | via `UserRepositoryConfiguration` (`U = User`) |
| `InMemoryUserRepositoryWriter<U extends User>` | `UserRepositoryWriter<U>` | via `UserRepositoryConfiguration` (`U = User`) |

Generic base classes for the trainee and employee implementations. The writer uses the default
[`InMemoryRepositoryWriter`](../readme.md) behavior and writes only to the storage of `U`.
