# In-Memory Trainee Repositories

Implementations of the [trainee ports](../../../../core/repositories/trainee/readme.md).

| Class | Extends | Implements | Spring bean |
|-------|---------|------------|-------------|
| `InMemoryTraineeRepositoryReader` | `InMemoryUserRepositoryReader<Trainee>` | `TraineeRepositoryReader` | `@Service` |
| `InMemoryTraineeRepositoryWriter` | `InMemoryUserRepositoryWriter<Trainee>` | `TraineeRepositoryWriter` | `@Service` |

## Reader

Uses the default [`InMemoryRepositoryReader`](../readme.md) behavior over the `Trainee` storage.
Plain `User` entities (and other user subtypes) are not visible.

## Writer

Keeps the `Trainee` and parent `User` storages in sync:

| Method | Behavior |
|--------|----------|
| `save` | `ConflictException` if the id exists in the `Trainee` storage; otherwise stores the trainee in both `User` and `Trainee` storages. |
| `update` | `NotFoundException` if the id is missing in the `Trainee` storage; otherwise replaces the entry in both storages. |
| `delete` | `NotFoundException` if the id is missing in the `Trainee` storage; otherwise removes the entry from both storages and returns the trainee. |

Uniqueness and existence are checked only against the `Trainee` storage, so saving a trainee overwrites a
`User` entry with the same id.

## Tests

`InMemoryTraineeRepositoryReaderTest` and `InMemoryTraineeRepositoryWriterTest` extend the reader/writer
contracts and additionally verify port implementation, isolation from plain users and `User` storage sync.
