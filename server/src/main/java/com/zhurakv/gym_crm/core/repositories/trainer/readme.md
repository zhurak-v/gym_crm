# Trainer Repositories

Ports for [`Trainer`](../../models/entities/trainer/readme.md).

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `TrainerRepositoryReader` | `EmployeeRepositoryReader<Trainer>` | `findBySpecializationsAndAudiences(specializations, audiences)` — trainers offering **all** given specializations and working with **all** given audiences. An empty set matches any trainer.<br>`findFreeTrainers(type, audience, startedAt, finishedAt)` — trainers offering `type` and working with `audience` who have no [training](../../models/entities/training/readme.md) overlapping the given interval. |
| `TrainerRepositoryWriter` | `EmployeeRepositoryWriter<Trainer>` | — |
