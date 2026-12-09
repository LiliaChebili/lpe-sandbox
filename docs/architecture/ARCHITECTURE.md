# Architecture du MVP

## Organisation mise en œuvre

Le navigateur utilise React. La connexion passe par Keycloak en Authorization Code avec PKCE S256. Le jeton d’accès reste en mémoire dans l’adaptateur ; il n’est pas stocké dans localStorage. L’API Spring Boot valide signature, expiration, émetteur et audience, puis convertit `lpe_roles` en autorités `ROLE_*`.

Le domaine annonces regroupe publication, consultation et retrait. JPA persiste dans PostgreSQL ; Flyway crée le schéma et Hibernate le valide. Le retrait est logique avec date et identifiant du modérateur. Le service profils décrit ci-dessous constitue un second domaine indépendant ; aucune gateway supplémentaire n’est ajoutée.

```mermaid
flowchart LR
  U[Navigateur React] -->|OIDC + PKCE| K[Keycloak]
  U -->|Bearer /api/annonces| N[Nginx :3000]
  N --> A[annonces-service :8081]
  A -->|Clés JWKS| K
  A --> P[(PostgreSQL annonces)]
  K --> D[(PostgreSQL identité)]
  M[Prometheus optionnel] -->|Port interne 8082| A
```

Compose est destiné au développement sur localhost en HTTP. L’API et les bases ont des responsabilités séparées. L’émetteur JWT public reste `http://localhost:8080/realms/lpe`, tandis que le téléchargement des clés dans Docker utilise `http://keycloak:8080/.../certs`.

L’exposition publique HTTPS relève de la cible Kubernetes décrite dans `infra/kubernetes/`. Elle n’est pas déployée. Le contrat local du bac à sable original est préservé dans `experiments/sandbox/`.

## Contrat API

| Méthode et route | Autorisation | Résultat |
| --- | --- | --- |
| `GET /api/annonces?type=DON&page=0&taille=12` | MEMBRE ou MODERATEUR | `200`, liste des annonces actives, page, totalPages et total |
| `POST /api/annonces` | MEMBRE ou MODERATEUR | `201`, annonce créée |
| `DELETE /api/annonces/{uuid}` | MODERATEUR | `204`, retrait logique idempotent |

`type` est optionnel pour la liste ; valeurs `DON` ou `TROC`. Page à partir de 0, taille de 1 à 50. Tri antéchronologique puis identifiant. Le corps de publication contient `titre` (1 à 120 caractères), `description` (1 à 3000), `type`. Les textes sont nettoyés aux extrémités. Aucun identifiant d’auteur n’est accepté depuis le formulaire : il provient du jeton.

Sans authentification : `401`. Rôle insuffisant : `403`. Entrée invalide : `400`. Identifiant absent lors d’un retrait : `404`. Modification concurrente : `409`. L’API ne renvoie pas les identifiants internes des auteurs/modérateurs dans les listes.

Décisions d’implémentation prises pour le MVP sous l’autorisation donnée : lecture réservée aux membres et modérateurs, pagination, retrait logique, client `lpe-web`, Compose avec Keycloak et base d’identité dédiée. Ces choix précisent les points ouverts sans modifier les technologies validées.

## Livraison préparée

```mermaid
flowchart LR
  P[Push ou MR] --> T[Tests Java + React]
  T --> J[Rapport JaCoCo]
  J --> B{Branche principale ?}
  B -->|Oui| S[SonarQube / Quality Gate bloquant]
  S --> I[Build des deux images]
  I --> V[Trivy HIGH / CRITICAL]
  V --> R[Publication au registre]
  R --> K[Déploiement manuel documenté]
```

Le fichier `.gitlab-ci.yml` est préparé, mais aucun pipeline distant n’a été exécuté. Les tests d’intégration de la CI utilisent PostgreSQL. SonarQube analyse le module Java et sa couverture ; les tests React sont un job distinct. L’analyse des branches/MR n’est pas présumée disponible dans l’édition gratuite : le Quality Gate et la publication sont limités à la branche principale.

Configurer `SONAR_HOST_URL`, `SONAR_TOKEN` (masqué/protégé), `SONAR_PROJECT_KEY`, le registre GitLab et un runner Docker-in-Docker privilégié avec certificats TLS partagés (`/certs/client`) et répertoire de build partagé. La publication ne se produit qu’après les contrôles. Les seuils SonarQube restent à configurer ; Trivy bloque HIGH et CRITICAL. La sécurité réelle des images reste à mesurer par le premier scan.

Références consultées pour l’implémentation : [adaptateur JavaScript Keycloak](https://www.keycloak.org/securing-apps/javascript-adapter), [validation JWT Spring Security](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html), [versions Keycloak](https://www.keycloak.org/downloads), [versions Trivy](https://github.com/aquasecurity/trivy/releases/).

## Service utilisateurs (extension demandée)

`utilisateurs-service` utilise le même contrat JWT que les annonces, sa propre migration Flyway et sa propre base PostgreSQL. API 8083, métriques 8084. GET/PUT `/api/utilisateurs/me` sont réservés aux rôles MEMBRE/MODERATEUR, pour le sujet du jeton uniquement. Aucun identifiant arbitraire n’est routé. L’API refuse les propriétés inconnues et les valeurs dépassant les limites.

GET retourne `nomAffiche`, `biographie`, `ville`, `modifieLe` ; avant la première sauvegarde les textes sont vides et la date nulle. PUT remplace ces trois textes, avec un nom obligatoire ; les champs optionnels peuvent être effacés. Réponse 200, erreurs 400/401/403 et 409 en cas de conflit concurrent. Le profil n’est pas public. Le nom de connexion et les rôles restent ceux de Keycloak.

```mermaid
flowchart LR
  R[React] --> N[Nginx]
  N -->|/api/annonces| A[annonces-service]
  N -->|/api/utilisateurs| U[utilisateurs-service]
  A --> DA[(Base annonces)]
  U --> DU[(Base profils)]
  A -->|JWKS| K[Keycloak]
  U -->|JWKS| K
```

La CI teste les deux modules Java dans deux bases PostgreSQL distinctes, collecte leurs rapports et construit/scanne/publie trois images (annonces, utilisateurs, frontend). La première exécution distante reste à effectuer.
