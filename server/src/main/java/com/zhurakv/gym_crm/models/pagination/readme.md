# Pagination

Contract describing which slice of a result set should be returned by
[`RepositoryReader.findAll`](../../repositories/readme.md).

```java
public interface Pagination {
    @PositiveOrZero long offset();
    @Positive int length();
}
```

| Method | Constraint | Description |
|--------|------------|-------------|
| `offset()` | `>= 0` | Number of entities to skip. |
| `length()` | `> 0` | Maximum number of entities to return. |

An offset beyond the number of available entities produces an empty result.
