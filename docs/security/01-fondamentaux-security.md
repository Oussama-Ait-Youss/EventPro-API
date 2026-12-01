## 1.1. Authentification et autorisation
[//]: # (L’authentification est le processus de confirmation de l’identité d’un utilisateur. )
[//]: # (L’autorisation est le processus consistant à donner à un utilisateur l’autorisation d’accéder à un emplacement physique ou à une ressource basée sur des informations &#40;par exemple, un document, une base de données, une application ou un site Web&#41;. )
[//]: # (Le code de réponse HTTP 401 s’affiche lorsqu’un utilisateur tente d’accéder à une ressource sans fournir les identifiants requis, comme un nom d’utilisateur et un mot de passe valide. C’est un peu comme essayer d’ouvrir une porte verrouillée sans avoir les bonnes clés.)
[//]: # (Une erreur HTTP 403, à son tour, survient lorsque l’utilisateur est correctement authentifié, mais ne dispose pas des droits nécessaires pour accéder à la ressource demandée. Même avec des identifiants valides, l’accès reste bloqué. C’est un peu comme si l’on vous laissait ouvrir la porte, mais sans autorisation d’entrer.)
[//]: # (1. RBAC &#40;Role-Based Access Control&#41;)

[//]: # (   Définition : Le RBAC est un modèle de contrôle d'accès basé sur les rôles des utilisateurs. Chaque rôle possède un ensemble de permissions qui déterminent les actions autorisées.)

[//]: # ()
[//]: # (Exemple :)

[//]: # (Rôle	Permissions)

[//]: # (ADMIN	Créer, modifier, supprimer)

[//]: # (MANAGER	Consulter, modifier)

[//]: # (USER	Consulter)
[//]: # (1. Rôle &#40;Role&#41;)

[//]: # (   Un rôle représente la fonction ou la responsabilité d'un utilisateur dans une application. Il permet de regrouper plusieurs permissions.)

[//]: # ()
[//]: # (Exemple : ADMIN, USER, MANAGER.)

[//]: # (2. Permission)

[//]: # (   Une permission représente le droit d'effectuer une action précise dans une application.)

[//]: # ()
[//]: # (Exemple : CREATE_USER, DELETE_USER, READ_USER, UPDATE_USER.)

[//]: # (3. Authority &#40;Autorité&#41;)

[//]: # (   Une authority, dans Spring Security, représente un droit accordé à un utilisateur. Elle peut représenter un rôle ou une permission.)

[//]: # ()
[//]: # (Exemple : ROLE_ADMIN, DELETE_USER.)
[//]: # (ROLE + PERMISSION = GRANTED AUTHORITY)
[//]: # (Le principe du moindre privilège &#40;PoLP&#41; est un principe de sécurité qui consiste à donner à chaque utilisateur uniquement les droits et les permissions nécessaires pour accomplir ses tâches, sans lui accorder de privilèges supplémentaires, afin de limiter les risques de sécurité.)

## 1.2. Principales attaques Web
## 1. Brute Force (attaque par force brute)

[//]: # (   Une attaque qui consiste à essayer plusieurs mots de passe jusqu'à trouver le bon et accéder à un compte.)

[//]: # ()
[//]: # (Exemple EventPro : un attaquant essaie plusieurs mots de passe pour accéder au compte d'un administrateur.)
## 2. Cross-Site Scripting (XSS)

[//]: # (   Une attaque qui consiste à injecter du code JavaScript malveillant dans une page web pour l'exécuter dans le navigateur des utilisateurs.)

[//]: # ()
[//]: # (Exemple EventPro : un attaquant insère un script malveillant dans la description d'un événement.)
## 3. Cross-Site Request Forgery (CSRF)

[//]: # (   Une attaque qui consiste à faire exécuter une action à un utilisateur authentifié sans son consentement.)

[//]: # ()
[//]: # (Exemple EventPro : un client connecté clique sur un lien malveillant qui provoque l'annulation de sa réservation à son insu.)
## 4. Session Fixation

[//]: # (   Une attaque qui consiste à imposer un identifiant de session connu par l'attaquant à une victime avant son authentification, afin de réutiliser cette session après sa connexion.)

[//]: # ()
[//]: # (Exemple EventPro : un attaquant impose une session à un client avant sa connexion pour accéder ensuite à son compte.)
## 5. Session Hijacking (vol de session)

[//]: # (   Une attaque qui consiste à voler l'identifiant de session d'un utilisateur déjà authentifié pour accéder à son compte sans connaître son mot de passe.)

[//]: # ()
[//]: # (Exemple EventPro : un attaquant vole le cookie de session d'un organisateur pour accéder à son compte.)
## 6. Broken Object Level Authorization (BOLA)

[//]: # (   Une attaque qui exploite l'absence de vérification des droits d'accès à une ressource pour consulter ou modifier les données d'un autre utilisateur.)

[//]: # ()
[//]: # (Exemple EventPro : un client modifie l'identifiant d'une réservation dans l'URL pour accéder à la réservation d'un autre client.)

## 1.3. Sécurité des communications

## 1. HTTPS (HyperText Transfer Protocol Secure)

[//]: # (   HTTPS est la version sécurisée du protocole HTTP. Il utilise TLS pour sécuriser la communication entre le client et le serveur.)

[//]: # ()
[//]: # (Exemple EventPro : protéger les identifiants et les informations de paiement des clients pendant leur transmission.)
## 2. TLS (Transport Layer Security)

[//]: # (   TLS est un protocole de sécurité qui permet de chiffrer les données échangées entre le client et le serveur.)

[//]: # ()
[//]: # (Il garantit trois éléments : la confidentialité, l'intégrité et l'authenticité.)
## 3. Confidentialité

[//]: # (   La confidentialité garantit que seules les personnes autorisées peuvent lire les données.)

[//]: # ()
[//]: # (Exemple EventPro : un attaquant ne peut pas lire le mot de passe transmis dans une connexion HTTPS correctement sécurisée.)
## 4. Intégrité

[//]: # (   L'intégrité garantit que les données ne sont pas modifiées pendant leur transmission sans que cela soit détecté.)

[//]: # ()
[//]: # (Exemple EventPro : un attaquant ne peut pas modifier le montant d'une réservation pendant sa transmission sans être détecté.)
## 5. Authenticité

[//]: # (   L'authenticité permet de vérifier l'identité de la personne ou du serveur avec lequel on communique.)

[//]: # ()
[//]: # (Exemple EventPro : le certificat TLS permet au navigateur de vérifier l'identité du serveur EventPro.)
## 6. HSTS (HTTP Strict Transport Security)

[//]: # (   HSTS est un mécanisme de sécurité qui oblige le navigateur à utiliser uniquement HTTPS pour communiquer avec un site web, une fois la politique HSTS connue.)

[//]: # ()
[//]: # (Objectif : empêcher les attaques qui cherchent à remplacer une connexion HTTPS par une connexion HTTP non sécurisée.)
## 7. Pourquoi HTTPS est indispensable pour HTTP Basic ?

[//]: # (   HTTP Basic est un mécanisme d'authentification qui transmet le nom d'utilisateur et le mot de passe encodés en Base64 dans le header Authorization.)

[//]: # ()
[//]: # (Le problème : Base64 est un encodage, pas un chiffrement. Un attaquant qui intercepte les données sur HTTP peut facilement retrouver les identifiants.)

[//]: # ()
[//]: # (HTTPS permet de chiffrer cette communication et de protéger les identifiants.)
## 1.4. Sécurité des API REST
## 1. Pourquoi le frontend ne peut pas assurer seul la sécurité du backend ?

[//]: # (   Le frontend s'exécute dans le navigateur de l'utilisateur. Son code et ses requêtes peuvent être inspectés, modifiés ou contournés.)

[//]: # ()
[//]: # (Le backend doit donc vérifier lui-même l'authentification, les permissions et la validité des données reçues.)

[//]: # ()
[//]: # (Exemple EventPro : cacher le bouton « Supprimer un événement » pour un client ne suffit pas. Le backend doit également vérifier ses permissions.)
## 2. Les risques liés aux appels directs avec Postman et cURL

[//]: # (   Postman et cURL sont des outils qui permettent d'envoyer des requêtes HTTP directement au backend sans passer par le frontend.)

[//]: # ()
[//]: # (Un utilisateur malveillant peut ainsi contourner les restrictions du frontend.)

[//]: # ()
[//]: # (Exemple EventPro : un client envoie directement une requête DELETE pour supprimer un événement réservé aux administrateurs.)

[//]: # ()
[//]: # (Si le backend ne vérifie pas les permissions, l'opération peut réussir.)
## 3. OWASP API Security Top 10

[//]: # (   OWASP API Security Top 10 est une liste des dix principaux risques de sécurité liés aux API. Voici les vulnérabilités de l'édition 2023, avec des définitions simples.)

[//]: # (   OWASP API Security Top 10+1)

[//]: # ()
[//]: # (Vulnérabilité	Définition simple	Exemple EventPro)

[//]: # (API1 — BOLA	Accéder à un objet sans autorisation.	Consulter la réservation d'un autre client.)

[//]: # (API2 — Broken Authentication	Exploiter une authentification mal sécurisée.	Accéder au compte d'un organisateur.)

[//]: # (API3 — BOPLA	Accéder ou modifier des propriétés non autorisées.	Modifier son propre rôle en ADMIN.)

[//]: # (API4 — Unrestricted Resource Consumption	Consommer trop de ressources sans limitation.	Envoyer des milliers de requêtes pour surcharger le serveur.)

[//]: # (API5 — BFLA	Accéder à une fonctionnalité non autorisée.	Un client supprime un événement.)

[//]: # (API6 — Unrestricted Access to Sensitive Business Flows	Abuser d'une fonctionnalité métier sensible.	Réserver automatiquement tous les billets disponibles.)

[//]: # (API7 — SSRF	Forcer le serveur à envoyer des requêtes vers des destinations non autorisées.	Accéder indirectement à un service interne.)

[//]: # (API8 — Security Misconfiguration	Exploiter une mauvaise configuration de sécurité.	Exposer des endpoints Actuator sensibles.)

[//]: # (API9 — Improper Inventory Management	Mal gérer les versions et les endpoints de l'API.	Laisser accessible une ancienne API vulnérable.)

[//]: # (API10 — Unsafe Consumption of APIs	Faire confiance aux API externes sans vérification.	Accepter des données non validées d'une API de paiement.)

## 4. Defense in Depth (défense en profondeur)

[//]: # (   La défense en profondeur est une stratégie qui consiste à utiliser plusieurs couches de sécurité pour protéger une application.)

[//]: # ()
[//]: # (Si une couche de sécurité échoue, les autres continuent à protéger le système.)

[//]: # ()
[//]: # (Exemple EventPro :)
USER -> HTTPS-TLS -> RATE LIMITIONG -> AUTHENTIFICATION -> AUTHORIZATION -> DATA VALIDATION -> LOGIC MATER -> DATA BASE


