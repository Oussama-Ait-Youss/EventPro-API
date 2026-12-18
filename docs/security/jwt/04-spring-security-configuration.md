# Spring Security Configuration

`SecurityConfig` is the only active `SecurityFilterChain`. It uses stateless sessions, disables HTTP Basic and form login, and registers `JwtAuthenticationFilter` before `UsernamePasswordAuthenticationFilter`.

CSRF is disabled because this REST API uses bearer headers and explicit refresh-token bodies rather than authentication cookies. CORS allows `http://localhost:4200` explicitly.

Auth paths `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, and `/api/auth/logout` are public. `/api/auth/me` requires a valid access token.
