# Trainee

A gym client who attends trainings under a membership plan.

**Extends:** [`User`](../user/readme.md)

## Fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `status` | `UserStatus` | Yes | Inherited from `User`. |
| `roles` | `Set<Role>` | No | Inherited from `User`. |
| `plan` | `MembershipPlan` | No | [Membership plan](../membership_plan/readme.md) the trainee is enrolled in. |
