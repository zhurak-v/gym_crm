# In-Memory Permission Repositories

Implementations of the [permission ports](../../../../core/repositories/permission/readme.md).

| Class | Implements | Spring bean | Notes |
|-------|------------|-------------|-------|
| `InMemoryPermissionRepositoryReader` | `PermissionRepositoryReader` | `@Service` | `findByServiceAndAction` requires both values to match. |
| `InMemoryPermissionRepositoryWriter` | `PermissionRepositoryWriter` | `@Service` | Default writer behavior. |
