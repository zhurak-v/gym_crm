# Period

Entity representing a date range with a mandatory start date and an optional end date.
A period without an end date is considered **open** (ongoing).

**Extends:** `AbstractEntity<Long>`

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `startDate` | `LocalDate` | No | First day of the period (inclusive). |
| `endDate` | `LocalDate` | Yes (via `close`) | Last day of the period (inclusive); `null` if open. |

## Constructors
- `Period(id, createdAt, updatedAt, startDate, endDate)` — restore an existing period.
- `Period(id, startDate, endDate)` — create a new period.
- `Period(id, startDate)` — create a new open period.

## Behavior

| Method | Description |
|--------|-------------|
| `isOpen()` | `true` if `endDate` is `null`. |
| `close(endDate)` | Sets the end date and updates `updatedAt` to the current time. |
| `contains(date)` | `true` if `date` is within `[startDate, endDate]`; open periods have no upper bound. |
| `overlaps(from, to)` | `true` if the range `[from, to]` intersects this period. |

## Validation
- `endDate` must not be before `startDate`; otherwise `IllegalArgumentException`
  (`"endDate must not be before startDate"`) is thrown. Applies to constructors and `close`.
