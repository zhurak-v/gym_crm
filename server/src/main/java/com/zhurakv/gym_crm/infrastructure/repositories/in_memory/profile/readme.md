# In-Memory Profile Repositories

Implementations of the [profile ports](../../../../core/repositories/profile/readme.md).

| Class | Implements | Spring bean | Notes |
|-------|------------|-------------|-------|
| `InMemoryProfileRepositoryReader` | `ProfileRepositoryReader` | `@Service` | `findByUserId` returns the first profile whose `user().id()` matches. |
| `InMemoryProfileRepositoryWriter` | `ProfileRepositoryWriter` | `@Service` | Writes only to the `Profile` storage. |
