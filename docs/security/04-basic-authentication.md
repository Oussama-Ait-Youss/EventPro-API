### 3.2 HTTP Basic Authentication
La RFC 7617 décrit le mécanisme Basic. Le client construit username:password, encode la chaîne en Base64 puis l'envoie dans Authorization à chaque requête en mode stateless. Base64 est réversible, sans clé : `user:pass` devient `dXNlcjpwYXNz` et peut être décodé immédiatement. Ce n'est ni un chiffrement ni un hash.

```http
GET /api/v1/auth/me HTTP/1.1
Authorization: Basic dXNlcjpwYXNz
```
Sans identifiants valides, un endpoint protégé renvoie 401 et `WWW-Authenticate: Basic realm="EventPro"`. Le filtre BasicAuthenticationFilter traite les identifiants. Avantages : simplicité, compatible cURL/Postman, pas de gestion de jetons. Limites : secret envoyé à chaque requête, coût du hash à chaque vérification, révocation/logout navigateur peu pratiques. TLS obligatoire en production.

```mermaid
sequenceDiagram
 participant C as Client
 participant S as EventPro
 C->>S: GET /auth/me sans identifiants
 S-->>C: 401 + WWW-Authenticate
 C->>S: Authorization Basic base64(username:password)
 S->>S: Authentification puis autorisation
 S-->>C: 200 si autorisé
```


Sources : voir README.md.
