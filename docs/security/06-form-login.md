### 3.6 Form Login (théorie uniquement)
Le navigateur reçoit une page HTML de connexion par défaut (DefaultLoginPageGeneratingFilter) si aucune page personnalisée n'est configurée. UsernamePasswordAuthenticationFilter intercepte POST /login, crée une demande d'authentification et appelle AuthenticationManager puis DaoAuthenticationProvider. En cas de succès, la stratégie de session est exécutée et le contexte est enregistré via un SecurityContextRepository incluant HttpSessionSecurityContextRepository ; le conteneur envoie JSESSIONID si nécessaire. Un échec déclenche généralement une redirection /login?error. defaultSuccessUrl configure la destination par défaut, failureUrl celle d'échec, successHandler/failureHandler permettent de personnaliser le traitement. loginPage indique une page personnalisée à fournir par l'application. Le formulaire doit transmettre un token CSRF. LogoutFilter traite le logout (POST /logout avec CSRF par défaut) et nettoie la session.

```java
// Exemple documentaire seulement, ne pas ajouter au POC Basic.
http.formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/home")
    .failureUrl("/login?error").permitAll());
```
```mermaid
sequenceDiagram
 participant B as Navigateur
 participant F as Spring Security
 participant S as Session
 B->>F: GET /login
 F-->>B: Formulaire + token CSRF
 B->>F: POST /login
 F->>F: Vérification CSRF et authentification
 alt Succès
 F->>S: Renouveler ID et enregistrer SecurityContext
 F-->>B: Redirection + JSESSIONID si nécessaire
 B->>F: Requête suivante + cookie
 F->>S: Charger le contexte
 else Échec
 F-->>B: Redirection /login?error
 end
```

### 3.7 Comparaison
| Critère | Basic (POC stateless) | Form Login classique |
|---|---|---|
| Transmission | Header Authorization à chaque requête | POST formulaire puis cookie |
| Authentification | Chaque requête | Login initial puis contexte chargé |
| Session | Non utilisée par la sécurité | Oui |
| SecurityContext | Pour la requête | Persisté en session |
| Cookies | Non nécessaires | JSESSIONID |
| CSRF | Risque si navigateur renvoie Basic automatiquement | Protection nécessaire |
| Usage | API de test / clients explicites | Sites web avec session |
| Avantages | Simple, sans session | UX login/logout, secret non répété |
| Limites | Secret répété, logout difficile | Gestion de sessions et CSRF |


Sources : voir README.md.
