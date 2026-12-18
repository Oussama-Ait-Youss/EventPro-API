# Security File Explanations

- `JwtService`: creates and validates signed access tokens.
- `CustomUserDetailsService`: loads users and authorities from PostgreSQL.
- `JwtAuthenticationFilter`: verifies bearer tokens and establishes Spring Security authentication.
- `RefreshToken`: JPA entity whose database row contains a hash, user, dates, and revocation state.
- `RefreshTokenRepository`: provides pessimistic-write lookup for rotation and logout.
- `RefreshTokenService`: creates opaque tokens, hashes them, and performs transactional revoke/rotation.
- `AuthService`: handles registration, login, refresh, and logout.
- `AuthController`: exposes the public auth endpoints and authenticated `/me`.
- `CurrentUserService`: resolves the database user and supports owner/admin checks.
- `RestAuthenticationEntryPoint`: returns structured JSON 401 responses.
- `RestAccessDeniedHandler`: returns structured JSON 403 responses.
