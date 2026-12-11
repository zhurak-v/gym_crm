# Training Repositories

Ports for [`Training`](../../models/entities/training/readme.md).

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `TrainingRepositoryReader` | `RepositoryReader<Long, Training>` | `findByTrainee(id)` — trainings of the trainee with the given id. |
| `TrainingRepositoryWriter` | `RepositoryWriter<Long, Training>` | — |
