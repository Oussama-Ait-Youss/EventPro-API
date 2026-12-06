### 3.1 Configuration moderne
HttpSecurity est le builder qui construit la SecurityFilterChain. Le DSL lambda configure chaque fonctionnalité séparément.

| Méthode | Rôle et exemple |
|---|---|
| authorizeHttpRequests | Définir les règles : `a.anyRequest().authenticated()` |
| requestMatchers | Sélectionner méthode et chemin : `a.requestMatchers(HttpMethod.GET,"/api/v1/events/**").permitAll()` |
| csrf | Configurer la protection CSRF : `http.csrf(Customizer.withDefaults())` |
| cors | Activer l'intégration CORS : `http.cors(Customizer.withDefaults())` |
| sessionManagement | Choisir une politique : `s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)` |
| httpBasic | Activer HTTP Basic : `b.realmName("EventPro")` |
| exceptionHandling | Définir les handlers : `e.authenticationEntryPoint(entry).accessDeniedHandler(denied)` |

La première règle correspondante l'emporte : placer les règles spécifiques avant les règles générales et anyRequest en dernier.


Sources : voir README.md.
