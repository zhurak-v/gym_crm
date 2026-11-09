# Permission Repositories

Ports for [`Permission`](../../models/entities/permission/readme.md).

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `PermissionRepositoryReader` | `RepositoryReader<Long, Permission>` | `findByServiceAndAction(service, action)` — both values must match. |
| `PermissionRepositoryWriter` | `RepositoryWriter<Long, Permission>` | — |
