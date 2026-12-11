# Trainer

An employee who conducts trainings for trainees.

**Extends:** [`Employee`](../employee/readme.md)

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `status` | `UserStatus` | Yes | Inherited from `User`. |
| `roles` | `Set<Role>` | No | Inherited from `User`. |
| `workPeriods` | `Set<Period>` | Yes | Inherited from `Employee`. |
| `salary` | `BigDecimal` | Yes | Inherited from `Employee`. |
| `specializations` | `Set<Specialization>` | Yes | Training types the trainer offers; returned as an unmodifiable set. |
| `audiences` | `Set<Audience>` | Yes | Groups the trainer works with; returned as an unmodifiable set. |

## Enums

**Specialization:** `BODYBUILDING`, `BOXING`, `PILATES`, `YOGA`

**Audience:** `MEN`, `WOMEN`, `CHILDREN`
