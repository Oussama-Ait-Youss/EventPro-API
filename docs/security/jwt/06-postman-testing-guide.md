# Postman Testing Guide

1. Import `postman/EventPro-JWT.postman_collection.json`.
2. Set `baseUrl`, for example `http://localhost:8080`.
3. Register or log in a CLIENT.
4. Copy the returned access and refresh tokens.
5. Call `/api/auth/me` with `Authorization: Bearer {{clientAAccessToken}}`.
6. Call `/api/auth/refresh` and verify the old refresh token is rejected afterward.
7. Test `/api/auth/logout`, then retry the old refresh token.
8. Test role paths and cross-owner resource IDs last.

Do not commit real credentials or generated tokens.
