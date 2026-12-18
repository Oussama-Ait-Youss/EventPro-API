# JWT Authentication Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant F as JwtAuthenticationFilter
    participant J as JwtService
    participant U as UserDetailsService
    participant H as Controller
    C->>F: Authorization: Bearer token
    F->>J: Extract and verify signed claims
    J-->>F: Email and role claims
    F->>U: Load current database user
    U-->>F: Authorities and active status
    F->>H: Store authentication and continue
```

Login uses `AuthenticationManager` and the database-backed `DaoAuthenticationProvider`.
