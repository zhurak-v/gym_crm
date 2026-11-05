# Trainer

An employee who conducts trainings for trainees.

**Extends:** [`Employee`](../employee/readme.md)

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `roles` | `Set<Role>` | No | Inherited from `User`. |
| `workPeriods` | `Set<java.time.Period>` | No | Inherited from `Employee`. |
| `salary` | `BigDecimal` | Yes | Inherited from `Employee`. |
| `specializations` | `Set<Specialization>` | No | Training types the trainer offers; unmodifiable set. |
| `audiences` | `Set<TargetAudience>` | No | Groups the trainer works with; unmodifiable set. |

## Enums

**Specialization:** `BODYBUILDING`, `BOXING`, `PILATES`, `YOGA`

**TargetAudience:** `MEN`, `WOMEN`, `CHILDREN`
