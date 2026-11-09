# In-Memory Training Repositories

Implementations of the [training ports](../../../../core/repositories/training/readme.md).

| Class | Extends | Implements | Spring bean |
|-------|---------|------------|-------------|
| `InMemoryTrainingRepositoryReader` | `InMemoryRepositoryReader<Long, Training>` | `TrainingRepositoryReader` | `@Service` |
| `InMemoryTrainingRepositoryWriter` | `InMemoryRepositoryWriter<Long, Training>` | `TrainingRepositoryWriter` | `@Service` |

## Reader

Uses the default [`InMemoryRepositoryReader`](../readme.md) behavior over the `Training` storage.
`findByTrainee(id)` returns trainings whose trainee has the given id, in write order.

## Writer

Uses the default [`InMemoryRepositoryWriter`](../readme.md) behavior; writes only to the `Training` storage.

## Tests

`InMemoryTrainingRepositoryReaderTest` and `InMemoryTrainingRepositoryWriterTest` extend the reader/writer
contracts and additionally verify port implementation and `findByTrainee`.
