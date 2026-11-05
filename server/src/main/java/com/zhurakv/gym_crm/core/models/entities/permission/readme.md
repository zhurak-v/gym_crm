# Permission

Immutable permission to perform an `action` on a `service`.

**Extends:** `AbstractEntity<Long>`

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `service` | `String` | No | Target service or resource. |
| `action` | `String` | No | Allowed operation on the service. |

## Relationships
- Grouped into [`Role`](../role/readme.md)s.
