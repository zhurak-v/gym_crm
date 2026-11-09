# Exceptions

Application-level exceptions shared by `core` and its adapters. Each exception carries a machine-readable
`code` in addition to a human-readable message.

| Exception | Extends | Default code | Thrown when |
|-----------|---------|--------------|-------------|
| `AppException` | `RuntimeException` | — (passed explicitly) | Base type of all application exceptions. |
| `ConflictException` | `AppException` | `CONFLICT` | An operation conflicts with existing state (e.g. saving an entity whose id already exists). |
| `NotFoundException` | `AppException` | `NOT_FOUND` | A required entity does not exist (e.g. updating or deleting a missing entity). |

## Constructors
- `XxxException(message)` — uses the default code.
- `XxxException(code, message)` — overrides the code with a more specific one.

## Accessors
- `code()` — returns the error code.
- `getMessage()` — returns the error message.
