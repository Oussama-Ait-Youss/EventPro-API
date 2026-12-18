# RBAC and Anti-IDOR

The existing roles are `ADMIN`, `ORGANIZER`, `CLIENT`, and `CONTROL_AGENT`. Spring authorities are `ROLE_ADMIN`, `ROLE_ORGANIZER`, `ROLE_CLIENT`, and `ROLE_CONTROL_AGENT`.

Ownership is checked in event and reservation services. Event organizers and reservation clients cannot use another user's path identifier. Administrators may manage resources across users.

Payment, refund, and resource-specific endpoints should continue to enforce the service-level owner checks; frontend IDs are never an ownership proof.
