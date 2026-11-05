# Account

An account associated with a [`User`](../user/readme.md) that defines how the user authenticates in the system.

`Account` is a **mapped class** (mapped superclass): it is not used as a standalone model but defines the
common state and mapping inherited by concrete account types. Its constructors are `protected`, so only
subtypes — `EmailAccount`, `PasswordAccount`, `OAuthAccount` — are instantiated.

**Extends:** `AbstractEntity<Long>`

## Common fields

| Field | Type | Mutable | Description |
|-------|------|---------|-------------|
| `providerId` | `String` | No | Identifier of the user within the provider (email, login, OAuth subject). |
| `status` | `AccountStatus` | Yes | Current account status. |
| `verified` | `boolean` | Yes | Whether the account has been verified. |
| `user` | `User` | No | Owner of the account. |

**AccountStatus:** `ACTIVE`, `INACTIVE`, `SUSPENDED`

## Subtypes

### EmailAccount
| Method | Description |
|--------|-------------|
| `email()` | Returns `providerId` as the email address. |

### PasswordAccount
| Field / Method | Type | Description |
|----------------|------|-------------|
| `login()` | `String` | Returns `providerId` as the login. |
| `password` | `String` | Mutable credential. Must be stored hashed and never logged. |

### OAuthAccount
| Field / Method | Type | Description |
|----------------|------|-------------|
| `subject()` | `String` | Returns `providerId` as the OAuth subject (`sub`). |
| `issuer` | `String` | Immutable identity provider issuer (`iss`). |

## Why User and Account are separated

`User` describes **who** a person is in the system (roles, profile, trainee/trainer data).
`Account` describes **how** that person signs in. Splitting them gives the following opportunities:

- **Multiple sign-in methods per user.** One `User` can own several accounts at once, e.g. a login/password,
  an email (magic link / OTP) and one or more OAuth providers, all resolving to the same user.
- **Any authentication strategy.** Supported out of the box:
  - login + password (`PasswordAccount`);
  - passwordless email: magic link, one-time code (`EmailAccount`);
  - OAuth 2.0 / OpenID Connect: Google, GitHub, Microsoft, Keycloak, etc. (`OAuthAccount`, distinguished by `issuer`).
- **Easy extension.** A new method (phone/SMS, passkey/WebAuthn, LDAP, API key) is added as a new
  `Account` subtype without changing `User` or business logic tied to it.
- **Account linking and unlinking.** Providers can be connected or removed later without recreating the user
  or losing its roles, profile and training history.
- **Per-method lifecycle.** `status` and `verified` are tracked per account, so a single method can be
  suspended or await verification while the user's other methods keep working.
- **Uniform lookup.** Every account is identified by `providerId` (plus `issuer` for OAuth), giving a single
  way to resolve an incoming credential to a `User`.
- **Isolation of sensitive data.** Credentials live only in the relevant account type (e.g. `password` in
  `PasswordAccount`); `User` stays free of authentication details.
