# Identifiable

Contract for any domain object that has a unique identifier.

## Definition

```java
public interface Identifiable<ID extends Serializable> {
    @NotNull ID id();
}
```

| Member | Type | Description |
|--------|------|-------------|
| `id()` | `ID extends Serializable` | Unique identifier of the object. Must not be `null`. |

## Usage
- Extended by [`Entity`](../entities/readme.md) together with [`Auditable`](../auditable/readme.md).
- All entities in the system use `Long` as the identifier type.
