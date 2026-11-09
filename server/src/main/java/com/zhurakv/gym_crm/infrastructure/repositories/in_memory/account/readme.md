# In-Memory Account Repositories

Implementations of the [account ports](../../../../core/repositories/account/readme.md).

| Class | Implements | Spring bean | Notes |
|-------|------------|-------------|-------|
| `InMemoryAccountRepositoryReader<A>` | `AccountRepositoryReader<A>` | via `AccountRepositoryConfiguration` (`A = Account`) | `findByProviderId` searches the storage of `A`; `findAccountsByUser` always searches the shared `Account` storage, so it returns accounts of every type. |
| `InMemoryEmailAccountRepositoryReader` | `EmailAccountRepositoryReader` | No | `findByEmail` delegates to `findByProviderId`. |
| `InMemoryPasswordAccountRepositoryReader` | `PasswordAccountRepositoryReader` | `@Service` | `findByLogin` delegates to `findByProviderId`. |
| `InMemoryOAuthAccountRepositoryReader` | `OAuthAccountRepositoryReader` | `@Service` | `findBySubjectAndIssuer` requires both values to match. |
| `InMemoryEmailAccountRepositoryWriter` | `EmailAccountRepositoryWriter` | No | Also writes to the `Account` storage. |
| `InMemoryPasswordAccountRepositoryWriter` | `PasswordAccountRepositoryWriter` | `@Service` | Also writes to the `Account` storage. |
| `InMemoryOAuthAccountRepositoryWriter` | `OAuthAccountRepositoryWriter` | `@Service` | Also writes to the `Account` storage. |
