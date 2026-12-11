# Training

A scheduled session conducted by a trainer for a trainee.

**Extends:** [`AbstractEntity<Long>`](../readme.md)

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `trainer` | `Trainer` | No | [Trainer](../trainer/readme.md) conducting the training. |
| `trainee` | `Trainee` | No | [Trainee](../trainee/readme.md) attending the training. |
| `name` | `String` | No | Training name. |
| `type` | `Specialization` | No | Training type (see [trainer specializations](../trainer/readme.md#enums)). |
| `startedAt` | `Instant` | No | Start time. |
| `finishedAt` | `Instant` | No | End time. |

## Derived values

| Method | Returns |
|--------|---------|
| `duration()` | `Duration` between `startedAt` and `finishedAt`. |
| `finished()` | `true` if `finishedAt` is before the current time. |
