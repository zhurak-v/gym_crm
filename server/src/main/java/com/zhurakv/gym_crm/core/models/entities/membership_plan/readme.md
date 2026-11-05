# MembershipPlan

Subscription plan that a [`Trainee`](../trainee/readme.md) can be enrolled in.

**Extends:** `AbstractEntity<Long>`

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `name` | `String` | Yes | Plan name. |
| `description` | `String` | Yes | Plan description. |
| `price` | `BigDecimal` | Yes | Plan price. |
| `active` | `boolean` | Yes | Whether the plan is available. |

Constructors are `protected`.

## LimitedMembershipPlan

**Extends:** `MembershipPlan`

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `limit` | `Integer` | Yes | Usage limit of the plan. Not set by constructors; assign via `setLimit`. |

Constructors are `protected`.

