## Jour 1 — Fondamentaux de la sécurité Web

### 1.1 Authentification et autorisation
- Authentification : vérifier l'identité (qui es-tu ?). Exemple : le client fournit ses identifiants.
- Autorisation : vérifier le droit d'effectuer une opération (que peux-tu faire ?). Exemple : seul un organisateur ou un administrateur peut créer un événement.
- 401 Unauthorized : authentification absente ou invalide. 403 Forbidden : accès refusé, notamment lorsque l'utilisateur authentifié ne possède pas le droit requis.
- Rôle : fonction métier (CLIENT, ADMIN). Permission : action précise (CREATE_EVENT). Authority : droit représenté par une chaîne dans Spring Security, par exemple ROLE_ADMIN ou CREATE_EVENT.
- Principe du moindre privilège : donner uniquement les droits nécessaires à la tâche.

### 1.2 Attaques Web
| Attaque | Principe et exemple EventPro | Risque | Protection |
|---|---|---|---|
| Brute Force | Essais répétés de mots de passe du compte admin | Prise de compte | Limitation de débit, MFA, mots de passe robustes |
| XSS | Du contenu malveillant dans une description d'événement est exécuté dans le navigateur | Actions ou données volées | Encodage des sorties, sanitisation, CSP |
| CSRF | Un site tiers déclenche une action avec les identifiants automatiquement envoyés par le navigateur, par exemple une annulation | Action non souhaitée | Token CSRF, SameSite, vérification d'origine en complément |
| Session Fixation | Une victime s'authentifie avec un identifiant de session connu de l'attaquant | Usurpation | Renouveler l'identifiant après connexion |
| Session Hijacking | Un identifiant de session valide est dérobé | Usurpation | HTTPS, cookies Secure/HttpOnly, expiration et invalidation |
| BOLA | Un client tente d'accéder à une réservation appartenant à un autre client | Fuite ou modification de données | Vérifier côté service le propriétaire et les permissions sur chaque objet |

### 1.3 Communications
HTTPS = HTTP protégé par TLS. TLS fournit confidentialité (lecture interdite aux tiers), intégrité (détection de modifications) et authentification du serveur via son certificat, si correctement validé. HSTS indique au navigateur de n'utiliser que HTTPS pour le domaine après réception d'une politique valide. HTTP Basic encode les identifiants sans les chiffrer : HTTPS est indispensable hors localhost de test.

### 1.4 API REST
Le frontend peut masquer un bouton, mais Postman ou cURL peuvent envoyer directement une requête au backend. Chaque endpoint doit vérifier les droits indépendamment du frontend. Defense in Depth : plusieurs protections complémentaires (TLS, authentification, autorisation, validation, contrôle d'objet, journalisation, limitation de débit).

OWASP API Security Top 10 (2023) : API1 BOLA (contrôle d'objet manquant), API2 Broken Authentication (identité mal vérifiée), API3 Broken Object Property Level Authorization (champs accessibles/modifiables sans droit), API4 Unrestricted Resource Consumption (ressources sans limites), API5 Broken Function Level Authorization (fonction privilégiée exposée), API6 Unrestricted Access to Sensitive Business Flows (abus de parcours métier, ex. achat massif), API7 SSRF (serveur amené à contacter une destination non autorisée), API8 Security Misconfiguration (configuration dangereuse), API9 Improper Inventory Management (API anciennes ou inconnues), API10 Unsafe Consumption of APIs (confiance excessive dans les API tierces).


Sources : voir README.md.
