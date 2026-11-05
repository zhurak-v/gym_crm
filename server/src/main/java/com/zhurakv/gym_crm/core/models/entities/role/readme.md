# Role

Named group of [`Permission`](../permission/readme.md)s assigned to [`User`](../user/readme.md)s.

**Extends:** `AbstractEntity<Long>`

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `name` | `String` | No | Role name. |
| `permissions` | `Set<Permission>` | No | Permissions granted by the role; returned as an unmodifiable set. |

## Relationships
- `Role` → many [`Permission`](../permission/readme.md)
- [`User`](../user/readme.md) → many `Role`
