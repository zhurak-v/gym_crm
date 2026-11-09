# Membership Plan Repositories

Ports for [`MembershipPlan`](../../models/entities/membership_plan/readme.md) and its subtypes.

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `MembershipPlanRepositoryReader<P extends MembershipPlan>` | `RepositoryReader<Long, P>` | — |
| `LimitedMembershipPlanRepositoryReader` | `MembershipPlanRepositoryReader<LimitedMembershipPlan>` | — |
| `LimitedMembershipPlanRepositoryWriter` | `RepositoryWriter<Long, LimitedMembershipPlan>` | — |

`MembershipPlan` is abstract, so plans are written through subtype writers.
