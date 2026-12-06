### 2.2 Architecture de l'authentification
| Composant | Responsabilité |
|---|---|
| Authentication | Objet représentant une demande d'authentification ou une identité validée : principal, credentials, authorities, état. |
| AuthenticationManager | Contrat authenticate(Authentication) qui vérifie une demande. |
| ProviderManager | Implémentation qui délègue aux AuthenticationProvider compatibles. |
| AuthenticationProvider | Vérifie un type de demande d'authentification ; supports() indique les types acceptés. |
| DaoAuthenticationProvider | Authentifie un couple username/password à partir de UserDetailsService et PasswordEncoder. Vérifie aussi l'état du compte. |
| UserDetailsService | Charge un UserDetails par username ; ne compare pas lui-même les mots de passe. |
| UserDetails | Informations nécessaires à la sécurité : username, hash, authorities et état du compte. |
| PasswordEncoder | Produit un hash via encode() et vérifie via matches(). |
| SecurityContextHolder | Donne accès au contexte courant (généralement ThreadLocal côté Servlet), nettoyé à la fin du traitement. |

### 3.3 Gestion des mots de passe
PasswordEncoder transforme un mot de passe en représentation non réversible. BCryptPasswordEncoder génère un sel aléatoire intégré au hash et utilise un facteur de coût réglable (10 par défaut). Le sel empêche les hashes identiques pour un même mot de passe ; le coût ralentit les essais. matches() lit les paramètres du hash et compare sans déchiffrement.

| Algorithme | Propriété | Adapté aux mots de passe ? |
|---|---|---|
| MD5 | Rapide, collisions connues | Non |
| SHA-256 seul | Rapide, même salé reste trop rapide | Non |
| BCrypt | Adaptatif, sel intégré, limite d'entrée 72 octets | Oui, avec paramètres adaptés |
| Argon2id | Coût mémoire et calcul configurables | Oui, généralement préférable pour de nouveaux systèmes |

DelegatingPasswordEncoder utilise un préfixe `{id}` (ex. `{bcrypt}`) pour identifier l'encodeur et faciliter les migrations. Ne pas journaliser les mots de passe, ne pas stocker en clair, calibrer le coût, utiliser des secrets hors Git.

```java
PasswordEncoder encoder = new BCryptPasswordEncoder();
String hash = encoder.encode("demo-only");
boolean valid = encoder.matches("demo-only", hash);
```
```mermaid
flowchart TD
 A[Identifiants] --> B[ProviderManager] --> C[DaoAuthenticationProvider]
 C --> D[Charger UserDetails]
 D --> E[PasswordEncoder.matches]
 E -->|Valide| F[Authentication avec authorities]
 E -->|Invalide| G[Échec générique]
```


Sources : voir README.md.
