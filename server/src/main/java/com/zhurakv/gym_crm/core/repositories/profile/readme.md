# Profile Repositories

Ports for [`Profile`](../../models/entities/profile/readme.md).

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `ProfileRepositoryReader` | `RepositoryReader<Long, Profile>` | `findByUserId(userId)` — profile owned by the user. |
| `ProfileRepositoryWriter` | `RepositoryWriter<Long, Profile>` | — |
