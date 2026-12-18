# Refresh Token Rotation

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthService
    participant R as RefreshTokenService
    participant DB as PostgreSQL
    C->>A: Submit refresh token
    A->>R: Hash and lock token
    R->>DB: Verify, expire, revoke, rotate
    R-->>A: New opaque refresh token
    A-->>C: New access and refresh pair
```

The old refresh token is revoked transactionally. A pessimistic database lock prevents concurrent reuse. Logout revokes only the submitted token; access tokens remain valid until expiration.
