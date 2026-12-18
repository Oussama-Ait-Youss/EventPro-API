# JWT Fundamentals

EventPro uses short-lived HS256 access tokens and opaque refresh tokens.

- Access tokens contain `sub`, `iat`, `exp`, `role`, `uid`, and `jti`.
- Access tokens are signed with a Base64-decoded secret of at least 32 bytes.
- The access token lifetime is 15 minutes by default.
- Refresh tokens are 32 cryptographically random bytes, Base64 URL encoded, and never stored raw.
- PostgreSQL stores only the SHA-256 hash of each refresh token.
- The `.env.example` file is a placeholder template; Spring Boot does not import `.env` automatically.
