# Role Repositories

Ports for [`Role`](../../models/entities/role/readme.md).

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `RoleRepositoryReader` | `RepositoryReader<Long, Role>` | `findByName(name)` — case-sensitive match.<br>`findByPermissions(permissions)` — roles containing **all** given permissions; an empty list matches every role. |
| `RoleRepositoryWriter` | `RepositoryWriter<Long, Role>` | — |
