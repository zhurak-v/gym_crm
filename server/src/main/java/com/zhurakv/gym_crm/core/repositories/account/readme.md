# Account Repositories

Ports for [`Account`](../../models/entities/account/readme.md) and its subtypes.

## Readers

| Interface | Extends | Additional methods |
|-----------|---------|--------------------|
| `AccountRepositoryReader<A extends Account>` | `RepositoryReader<Long, A>` | `findByProviderId(providerId)` — account of type `A` with the given provider id.<br>`findAccountsByUser(userId)` — **all** accounts of the user, regardless of type. |
| `EmailAccountRepositoryReader` | `AccountRepositoryReader<EmailAccount>` | `findByEmail(email)` |
| `PasswordAccountRepositoryReader` | `AccountRepositoryReader<PasswordAccount>` | `findByLogin(login)` |
| `OAuthAccountRepositoryReader` | `AccountRepositoryReader<OAuthAccount>` | `findBySubjectAndIssuer(subject, issuer)` — both values must match. |

## Writers

| Interface | Extends |
|-----------|---------|
| `EmailAccountRepositoryWriter` | `RepositoryWriter<Long, EmailAccount>` |
| `PasswordAccountRepositoryWriter` | `RepositoryWriter<Long, PasswordAccount>` |
| `OAuthAccountRepositoryWriter` | `RepositoryWriter<Long, OAuthAccount>` |

`Account` is a mapped class, so there is no writer for it; accounts are written through subtype writers.
