# In-Memory Membership Plan Repositories

Implementations of the [membership plan ports](../../../../core/repositories/membership_plan/readme.md).

| Class | Implements | Spring bean | Notes |
|-------|------------|-------------|-------|
| `InMemoryMembershipPlanRepositoryReader<P>` | `MembershipPlanRepositoryReader<P>` | `@Service`; also via `MembershipPlanRepositoryConfiguration` (`P = MembershipPlan`) | Reading `MembershipPlan` returns plans of every subtype. |
| `InMemoryLimitedMembershipPlanRepositoryReader` | `LimitedMembershipPlanRepositoryReader` | `@Service` | — |
| `InMemoryLimitedMembershipPlanRepositoryWriter` | `LimitedMembershipPlanRepositoryWriter` | `@Service` | Also writes to the `MembershipPlan` storage. |
