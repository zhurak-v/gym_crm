# In-Memory Repository Configurations

Spring `@Configuration` classes that register the **generic** [in-memory repositories](../../../repositories/in_memory/readme.md)
as beans. Generic classes need an explicit entity type in their constructor, so they cannot be picked up by
component scanning and are declared with `@Bean` methods instead.

| Package | Configuration | Beans |
|---------|---------------|-------|
| `account` | `AccountRepositoryConfiguration` | `AccountRepositoryReader<Account>` → `InMemoryAccountRepositoryReader<>(Account.class)` |
| `employee` | `EmployeeRepositoryConfiguration` | `EmployeeRepositoryReader<Employee>`, `EmployeeRepositoryWriter<Employee>` |
| `membership_plan` | `MembershipPlanRepositoryConfiguration` | `MembershipPlanRepositoryReader<MembershipPlan>` |
| `user` | `UserRepositoryConfiguration` | `UserRepositoryReader<User>`, `UserRepositoryWriter<User>` |
