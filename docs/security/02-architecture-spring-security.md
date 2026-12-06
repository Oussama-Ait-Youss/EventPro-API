## Jour 2 — Architecture interne de Spring Security

### 2.1 Architecture des filtres
Un filtre Servlet intervient avant ou après le traitement d'une requête par le contrôleur. Tomcat fournit HttpServletRequest et HttpServletResponse. Spring Security s'intègre à la chaîne de filtres Servlet.

| Composant | Responsabilité |
|---|---|
| DelegatingFilterProxy | Pont entre le conteneur Servlet et le bean Spring springSecurityFilterChain. |
| FilterChainProxy | Sélectionne la première SecurityFilterChain correspondant à la requête ; il ne choisit pas un filtre d'authentification isolé. |
| SecurityFilterChain | Associe un matcher de requêtes à une liste ordonnée de filtres. Plusieurs chaînes sont possibles. |
| SecurityContextHolderFilter | Rend disponible le SecurityContext issu du repository ; le contexte contient l'Authentication courante, pas le mot de passe en clair. |
| BasicAuthenticationFilter | Lit Authorization: Basic, extrait les identifiants et appelle AuthenticationManager. En cas d'échec déclenche l'entry point. |
| UsernamePasswordAuthenticationFilter | Traite généralement POST /login avec username et password en Form Login. Absent du POC Basic seul. |
| AnonymousAuthenticationFilter | Installe une Authentication anonyme si aucune identité n'est disponible. Cela ne signifie pas que la personne est réellement connectée. |
| ExceptionTranslationFilter | Traduit les exceptions de sécurité provenant des filtres suivants en challenge/401 ou en refus/403. |
| AuthorizationFilter | Vérifie les règles d'accès à la requête avant le contrôleur. |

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

### 2.3 Rôles et authorities
GrantedAuthority représente un droit. Par convention hasRole("ADMIN") recherche ROLE_ADMIN ; hasAuthority("ROLE_ADMIN") recherche exactement cette chaîne. hasAuthority("CREATE_EVENT") teste une permission spécifique. User.withUsername("admin").roles("ADMIN") ajoute automatiquement ROLE_. Ne pas passer ROLE_ADMIN à roles() ou hasRole().

| Rôle du brief | Authority |
|---|---|
| ADMIN | ROLE_ADMIN |
| ORGANISATEUR | ROLE_ORGANISATEUR |
| AGENT_CONTROLE | ROLE_AGENT_CONTROLE |
| CLIENT | ROLE_CLIENT |

Si les enums métier sont en anglais (ORGANIZER, AGENT_CONTROL), effectuer un mapping explicite vers ces noms de sécurité. Les rôles ne remplacent pas le contrôle du propriétaire des réservations.

### 2.4 Ancienne et nouvelle configuration
WebSecurityConfigurerAdapter était une classe à étendre et à surcharger. Dépréciée en 5.7, supprimée en 6. La configuration moderne utilise des beans et le DSL lambda, sans héritage.

Ancien exemple (Spring Security 5 uniquement) :
```java
@Override
protected void configure(HttpSecurity http) throws Exception {
    http.authorizeRequests().anyRequest().authenticated().and().httpBasic();
}
```
Nouveau (Spring Security 6) :
```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(a -> a.anyRequest().authenticated())
        .httpBasic(Customizer.withDefaults()).build();
}
```

### 2.5 Schéma du flux (simplifié)
```mermaid
flowchart TD
 A[Client HTTP] --> B[Tomcat / Servlet Filter Chain]
 B --> C[DelegatingFilterProxy] --> D[FilterChainProxy]
 D --> E[Première SecurityFilterChain correspondante]
 E --> F[SecurityContextHolderFilter] --> G[BasicAuthenticationFilter]
 G -->|Identifiants présents| H[AuthenticationManager / ProviderManager]
 H --> I[DaoAuthenticationProvider]
 I --> J[UserDetailsService]
 I --> K[PasswordEncoder]
 J --> L[Authentication validée]
 K --> L
 L --> M[SecurityContextHolder]
 M --> N[AnonymousAuthenticationFilter]
 G -->|Sans identifiants| N
 G -->|Échec| X[401]
 N --> O[ExceptionTranslationFilter] --> P[AuthorizationFilter]
 P -->|Autorisé| Q[DispatcherServlet / Controller]
 P -->|Refus| O
 O -->|Non authentifié| X
 O -->|Droit insuffisant| Y[403]
```
Les filtres non pertinents sont omis ; ExceptionTranslationFilter enveloppe l'exécution des filtres en aval.


Sources : voir README.md.
