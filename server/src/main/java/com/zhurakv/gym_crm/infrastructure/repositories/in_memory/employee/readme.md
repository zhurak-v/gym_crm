# In-Memory Employee Repositories

Implementations of the [employee ports](../../../../core/repositories/employee/readme.md).

| Class | Implements | Spring bean | Notes |
|-------|------------|-------------|-------|
| `InMemoryEmployeeRepositoryReader<E extends Employee>` | `EmployeeRepositoryReader<E>` | via `EmployeeRepositoryConfiguration` (`E = Employee`) | — |
| `InMemoryEmployeeRepositoryWriter<E extends Employee>` | `EmployeeRepositoryWriter<E>` | via `EmployeeRepositoryConfiguration` (`E = Employee`) | Also writes to the `User` storage. |

Base classes for the [trainer](../trainer/readme.md) implementations.
