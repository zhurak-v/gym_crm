# In-Memory Trainer Repositories

Implementations of the [trainer ports](../../../../core/repositories/trainer/readme.md).

| Class | Implements | Spring bean | Notes |
|-------|------------|-------------|-------|
| `InMemoryTrainerRepositoryReader` | `TrainerRepositoryReader` | `@Service` | `findBySpecializationsAndAudiences` returns trainers whose sets contain **all** requested values; empty sets match any trainer. `findFreeTrainers` excludes trainers with a training overlapping `[startedAt, finishedAt)` (read from the `Training` storage); trainings that only touch the interval boundaries do not block a trainer. |
| `InMemoryTrainerRepositoryWriter` | `TrainerRepositoryWriter` | `@Service` | Also writes to the `Employee` and `User` storages. |
