# Tests cURL — Jour 5

Utiliser curl.exe sous PowerShell. Local uniquement.

```powershell
curl.exe -i http://localhost:8080/api/v1/events
curl.exe -i http://localhost:8080/api/v1/auth/me
curl.exe -i -u client:Client@123 http://localhost:8080/api/v1/auth/me
curl.exe -i -u client:wrong http://localhost:8080/api/v1/auth/me
curl.exe -i -u unknown:wrong http://localhost:8080/api/v1/auth/me
curl.exe -i -u client:Client@123 http://localhost:8080/api/v1/admin/dashboard
curl.exe -i -u admin:Admin@123 http://localhost:8080/api/v1/admin/dashboard
curl.exe -i -X OPTIONS -H "Origin: http://localhost:4200" -H "Access-Control-Request-Method: POST" -H "Access-Control-Request-Headers: authorization,content-type" http://localhost:8080/api/v1/events
```

Attendus : 200, 401 avec WWW-Authenticate, 200, 401, 401, 403, 200, preflight accepté.

- T01 : ANONYME — GET /api/v1/events → 200
- T02 : ANONYME — GET /api/v1/auth/me → 401
- T03 : CLIENT — GET /api/v1/auth/me → 401
- T04 : ANONYME — GET /api/v1/auth/me → 401
- T05 : CLIENT — GET /api/v1/auth/me → 200
- T06 : ORGANISATEUR — POST /api/v1/events → 201
- T07 : CLIENT — POST /api/v1/events → 403
- T08 : CLIENT — POST /api/v1/reservations → 201
- T09 : ORGANISATEUR — POST /api/v1/reservations → 403
- T10 : AGENT_CONTROLE — POST /api/v1/check-in → 200
- T11 : CLIENT — POST /api/v1/check-in → 403
- T12 : ADMIN — GET /api/v1/admin/dashboard → 200
- T13 : ORGANISATEUR — GET /api/v1/admin/dashboard → 403

Les POST autorisés exigent des JSON et données métier valides. Les variables Postman contiennent des objets vides à compléter.
