# MembershipPlan

Subscription plan that a [`Trainee`](../trainee/readme.md) can be enrolled in.

`MembershipPlan` is **abstract**: concrete plan types decide when a plan is active and what using it means.

**Extends:** `AbstractEntity<Long>`

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `name` | `String` | Yes | Plan name. |
| `description` | `String` | Yes | Plan description. |
| `price` | `BigDecimal` | Yes | Plan price. |

## Abstract behavior

| Method | Description |
|--------|-------------|
| `active()` | Whether the plan can currently be used. |
| `use()` | Consumes the plan once; returns `true` if it was used. |

Constructors are `protected`.

## LimitedMembershipPlan

Plan with a limited number of uses.

**Extends:** `MembershipPlan`

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `remaining` | `int` | Yes | Number of remaining uses. |

| Method | Description |
|--------|-------------|
| `active()` | `true` while `remaining > 0`. |
| `use()` | Decrements `remaining` and returns `true` if the plan is active; otherwise returns `false`. |

Constructors are `public`.
