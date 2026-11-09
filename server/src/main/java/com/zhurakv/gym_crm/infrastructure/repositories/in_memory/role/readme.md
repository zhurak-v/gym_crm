# In-Memory Role Repositories

Implementations of the [role ports](../../../../core/repositories/role/readme.md).

| Class | Implements | Spring bean | Notes |
|-------|------------|-------------|-------|
| `InMemoryRoleRepositoryReader` | `RoleRepositoryReader` | `@Service` | `findByName` is case-sensitive; `findByPermissions` returns roles containing all given permissions (an empty list matches every role). |
| `InMemoryRoleRepositoryWriter` | `RoleRepositoryWriter` | `@Service` | Default writer behavior. |
