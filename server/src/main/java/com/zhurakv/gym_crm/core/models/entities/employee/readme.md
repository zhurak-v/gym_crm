# Employee

A gym staff member. Base type for [`Trainer`](../trainer/readme.md).

`Employee` is a **mapped superclass** providing common state and mapping inherited by `Trainer`. It can also be instantiated directly.

**Extends:** [`User`](../user/readme.md)

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `status` | `UserStatus` | Yes | Inherited from `User`. |
| `roles` | `Set<Role>` | No | Inherited from `User`. |
| `workPeriods` | `Set<Period>` | Yes | Employment periods ([`Period`](../../period/readme.md)); returned as an unmodifiable set. |
| `salary` | `BigDecimal` | Yes | Current salary. |
