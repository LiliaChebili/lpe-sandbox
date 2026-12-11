# Instructions permanentes — La Petite Maison de l’Épouvante

## Reprise

Lire `docs/PROJECT_CONTEXT.md`, `README.md` et les sources concernées avant toute intervention. Ce dossier est la racine du monorepo. Le dossier parent contient un AGENTS.md de redirection et les outils locaux `.tools/` ; il ne fait pas partie du produit.

Le code et les rapports réels établissent ce qui est réalisé. Distinguer écrit, testé localement, testé avec dépendances réelles et déployé. Ne jamais présenter le pipeline ou les modèles Kubernetes comme exécutés sans preuve. Les documents historiques sous `docs/history/` ne décrivent pas l’état courant.

## Décisions à préserver

V1 : publication et consultation d’annonces DON/TROC, retrait par un MODERATEUR. Boutique, paiement, fanzine, chat, notifications et recommandations sont hors V1. Studio Ordinaire est distinct.

Architecture microservices dans un monorepo avec deux services métier : `api/annonces-service/` et `api/utilisateurs-service/`. Publication, consultation et modération restent dans ce service. React pour le front, Java 17/Spring Boot 3.5.8 pour l’API, PostgreSQL, Keycloak pour identité et rôles. Le service utilisateurs a été explicitement demandé et ajouté. Une gateway reste une option : ne pas ajouter de composant supplémentaire sans besoin validé.

Compose à la racine pour le développement local ; Dockerfile auprès de chaque composant. Cible Kubernetes avec Ingress HTTPS et déploiement manuel documenté de l’image publiée. Prometheus pour les métriques. SonarQube intervient dans la livraison, pas à l’exécution.

CI : GitHub Actions remplace GitLab sur instruction explicite du 10 décembre 2026. Le dépôt est `LiliaChebili/lpe-sandbox`, avec main et dev. `.github/workflows/pipeline.yml` orchestre les workflows réutilisables de chaque composant dans l’ordre annonces, utilisateurs, frontend. Tests et scans sur les PR vers main/dev et sur push main ; SonarQube puis publication GHCR uniquement sur main hors PR. Ne pas réintroduire GitLab à partir des documents historiques. Vérifier la branche locale avant toute opération Git ; ne pas supposer qu’elle correspond à celle affichée sur GitHub.

## Organisation et conventions

- `api/annonces-service/` : code, tests, build ; package `fr.petitemaison.annonces`.
- `web` : routes et DTO ; `application` : cas d’utilisation ; `domain` : modèles et règles ; `persistence` : accès PostgreSQL ; `security` : permissions.
- Migrations SQL versionnées dans `src/main/resources/db/migration/`. Ne pas modifier une migration déjà appliquée : en ajouter une nouvelle. Hibernate valide le schéma.
- `frontend/` : React/Vite, verrouillage des dépendances par `package-lock.json`. Utiliser `npm ci`.
- `infra/` : Keycloak, Prometheus, modèles Kubernetes ; `docs/` : décisions et preuves.
- `experiments/sandbox/` : bac à sable original conservé, exclu du build racine.
- Documentation et messages utilisateur en français. Suivre le style existant. Aucune convention de commits n’est imposée.

## Branches et pull requests

Règle validée le 11 décembre 2026 : développer chaque nouvelle fonctionnalité sur une branche issue de dev, puis ouvrir une PR vers dev. L'intégration vers main passe normalement par une PR dev → main. Ne pas développer directement une nouvelle fonctionnalité sur main ou dev.

Limiter les branches : une branche par fonctionnalité cohérente et livrable (exemple : feature/profil-utilisateur), incluant API, interface, migrations, tests, documentation et corrections de revue associées. Réutiliser cette branche tant que la PR n'est pas fusionnée ; ne pas créer une branche par fichier, couche technique ou petite correction de la même fonctionnalité. Ne pas regrouper des fonctionnalités indépendantes pour réduire artificiellement le nombre de branches. Avant de créer une branche, vérifier les branches existantes et les modifications locales pour préserver le travail en cours.

La CI vérifie chaque PR vers dev et main à l'ouverture, à chaque nouveau push sur sa branche source, à la réouverture, à la modification de la PR (notamment sa cible) et au passage prête pour revue. Pas de lancement au simple push sur une branche de fonctionnalité sans PR ni sur dev ; le push sur main conserve les contrôles et la livraison après fusion. SonarCloud et GHCR restent limités à main hors PR. Aucun push ou merge distant implicite.

## Sécurité

L’API contrôle les droits indépendamment du front : GET/POST pour MEMBRE ou MODERATEUR, DELETE pour MODERATEUR. Déduire l’auteur du sujet JWT, jamais du corps envoyé par le navigateur. Valider signature, émetteur, audience `lpe-api` et expiration. Rôles dans `lpe_roles`, préfixe `ROLE_`.

PKCE S256, client public `lpe-web`, Authorization Code ; pas de flux mot de passe ni de secret dans React. Les jetons restent en mémoire. Aucun secret ou jeton réel dans le dépôt, les logs ou les preuves. `.env` local ignoré, `.env.example` sans secrets ; `scripts/init-local.mjs` génère les secrets sans écraser un fichier existant.

Le retrait est logique avec audit minimal en base. Les métriques sur le port 8082 restent internes. Compose en HTTP/localhost et Keycloak `start-dev` sont réservés au développement ; Kubernetes exige HTTPS et identité configurée pour son domaine.

## Règle permanente : tests pour chaque service

À la demande explicite de l’utilisateur, chaque nouveau service doit être livré avec ses tests unitaires et d’intégration (cas métier, validations, permissions et isolation des données), exécutés avant livraison. Inclure les tests du frontend lorsque le service possède une interface. Compléter et relancer les tests des services impactés ; conserver les résultats et limites dans `docs/experimentation/`. Ne pas se limiter à créer des fichiers de test sans les exécuter. Cette règle s’applique aussi à `annonces-service`.

Les profils privés sont gérés par `utilisateurs-service` et sa base dédiée. Seules les routes GET/PUT `/api/utilisateurs/me` sont exposées aux membres/modérateurs. L’identité provient du JWT ; aucun accès au profil d’autrui, aucun changement de rôle ou mot de passe par cette API. Keycloak reste responsable de l’identité.

## Vérification

- `mvn verify` à la racine : tests unitaires, tests d’intégration et rapport JaCoCo. `mvn test` seul ne lance pas les classes `*IT`.
- `cd frontend`, puis `npm ci`, `npm test`, `npm run build`.
- Par défaut, les tests API utilisent H2 en mode PostgreSQL. `TEST_DATABASE_URL`, `TEST_DATABASE_USER`, `TEST_DATABASE_PASSWORD` permettent PostgreSQL réel pour les annonces. Le service utilisateurs emploie les variables `TEST_USERS_DATABASE_URL`, `TEST_USERS_DATABASE_USER`, `TEST_USERS_DATABASE_PASSWORD`. Toujours utiliser des bases de test séparées des données utilisateur.
- Les tests `AnnonceApiIT` simulent le décodeur ; `SecurityJwtIT` utilise de vrais JWT signés et un serveur JWKS local. Aucun des deux ne remplace le parcours navigateur avec Keycloak réel.
- Vérifier les changements à leur niveau et consigner résultats, limites et versions. Ne pas inventer de mesures ni annoncer de conformité RGAA sans audit.

## Autorisation et mémoire du projet

Avant toute intervention nécessitant des prérequis manuels côté utilisateur (comptes, accès, secrets, variables ou configuration externe), les annoncer dès le départ et préciser lesquels bloquent le travail. Ne pas attendre la fin de l'implémentation pour les signaler. Ne pas redemander les prérequis déjà confirmés réalisés. Cette préférence a été explicitement demandée le 11 décembre 2026.

Le 8 décembre 2026, l’utilisateur a donné carte blanche pour modifier le dossier et créer le MVP selon l’architecture validée. Cette autorisation couvre l’implémentation, la restructuration, les tests et la documentation de ce MVP : aucune validation préalable supplémentaire n’est requise pour ces changements. Elle remplace la demande précédente de validation avant modification.

Préserver les fichiers historiques ; ne supprimer aucun fichier existant sans nouvelle autorisation. Ne pas publier, provisionner des services payants ou changer les décisions validées par simple inférence. Après une évolution, mettre à jour le contexte, le README et les preuves pertinentes. Ne pas traiter les feuilles de route historiques comme de nouvelles demandes.
