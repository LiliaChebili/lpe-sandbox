# CI GitHub Actions

Le dépôt est hébergé sur GitHub : `LiliaChebili/lpe-sandbox`. À la demande de l’utilisateur le 10 décembre 2026, GitHub Actions remplace la préparation GitLab. Le fichier GitLab initial est conservé dans `history/gitlab-ci-before-github.yml` comme archive sans rôle dans la CI active.

## Fichiers et ordre

Tous les workflows sont dans `.github/workflows/` : GitHub impose ce dossier aux workflows réutilisables.

| Fichier | Responsabilité |
| --- | --- |
| `pipeline.yml` | Déclenchements et ordre des composants via `needs` |
| `annonces-service.yml` | Tests Java des annonces, puis appel de la construction et du scan |
| `utilisateurs-service.yml` | Tests Java des profils, puis appel de la construction et du scan |
| `frontend.yml` | Tests React, rapport JUnit, build Vite, puis construction et scan |
| `build-image.yml` | Construction Docker, Trivy HIGH/CRITICAL bloquant, archive de l’image validée |
| `quality.yml` | Analyse des deux modules Java et attente du Quality Gate SonarQube |
| `publish-image.yml` | Publication d’une image déjà scannée dans GHCR |

```mermaid
flowchart TD
  P[PR vers main/dev, push main ou lancement manuel] --> A[Annonces : tests puis build et scan]
  A --> U[Utilisateurs : tests puis build et scan]
  U --> F[Frontend : tests puis build et scan]
  F --> B{main hors PR ?}
  B -->|Oui| Q[SonarQube : Quality Gate]
  Q --> PA[Publication annonces]
  PA --> PU[Publication utilisateurs]
  PU --> PF[Publication frontend]
  B -->|Non| E[Fin de la CI sans publication]
```

Un échec empêche les composants suivants de démarrer. Les tests de chaque API utilisent un conteneur PostgreSQL éphémère propre au job, avec contrôle de disponibilité. Les rapports JUnit/JaCoCo et les classes Java sont conservés sept jours. Les images validées sont conservées un jour comme artefacts, puis réutilisées sans reconstruction pour publier exactement les images scannées. Après expiration, relancer le pipeline complet.

Chaque PR vers `dev` ou `main` déclenche la CI à l’ouverture, à chaque nouveau commit (`synchronize`), à la réouverture, à la modification (`edited`, notamment un changement de cible) et au passage prête pour revue. Les PR en brouillon sont également testées. Un changement de titre ou de description relance aussi la CI via `edited`. Les pushes sur une branche de fonctionnalité sans PR ou sur `dev` ne déclenchent pas une seconde CI ; si une PR `dev` → `main` est ouverte, ses nouveaux commits sont vérifiés par l’événement de PR. Le push sur `main` est conservé pour valider la version fusionnée puis lancer SonarCloud et la publication. Les workflows de composants utilisent uniquement `workflow_call` : ils ne se déclenchent pas séparément lors d’un push. Un nouveau run annule l’ancien sur une même branche hors `main` ; les publications sur `main` ne sont pas interrompues par cette règle.

## Configuration du dépôt

Flux de travail : créer une branche de fonctionnalité à partir de `dev`, pousser cette branche puis ouvrir une PR vers `dev`. Lorsque l’ensemble est prêt à être livré, ouvrir une PR `dev` → `main`. Une branche regroupe une fonctionnalité cohérente de bout en bout, ses tests et sa documentation ; les corrections de revue continuent sur cette même branche. Les déclenchements CI n’imposent pas à eux seuls une protection contre les fusions : les règles de protection GitHub restent une configuration distincte, non modifiée ici.

Dans **Settings → Secrets and variables → Actions** :

| Type | Nom | Valeur attendue |
| --- | --- | --- |
| Secret | `SONAR_TOKEN` | Jeton d’analyse du projet SonarQube |
| Variable | `SONAR_HOST_URL` | `https://sonarcloud.io` pour SonarQube Cloud Europe |
| Variable | `SONAR_PROJECT_KEY` | `LiliaChebili_lpe-sandbox` |
| Variable | `SONAR_ORGANIZATION` | `liliachebili` |
| Variable facultative | `FRONTEND_KEYCLOAK_URL` | URL publique Keycloak ; défaut local `http://localhost:8080` |

Le 11 décembre 2026, l’utilisateur confirme avoir configuré l’organisation, le projet, le token et les variables sur SonarCloud/GitHub. Ces réglages sont déclarés réalisés, sans vérification distante dans cette intervention. Le workflow transmet désormais `sonar.organization` en plus de la clé projet. Aucun jeton réel n’est enregistré dans les fichiers.

Configurer les seuils du Quality Gate sur SonarQube. Une variable ou un secret SonarQube absent fait échouer `main` avant publication ; le contrôle n’est pas ignoré. L’analyse SonarQube couvre les deux modules Java ; les tests frontend sont indépendants et ne constituent pas une analyse Sonar du JavaScript.

Les runners `ubuntu-24.04` hébergés par GitHub exécutent les jobs. Docker est utilisé directement, sans runner GitLab ni Docker-in-Docker. Java 17 et Node 22 sont sélectionnés par les actions de préparation ; Maven est celui du runner. Les versions Maven des Dockerfiles restent inchangées.

GHCR utilise le `GITHUB_TOKEN` automatique, avec `packages: write` limité aux jobs de publication. Aucun PAT n’est nécessaire. Les paramètres de l’organisation doivent autoriser cette publication ; pour un package préexistant, vérifier l’accès du dépôt. Les tags sont `ghcr.io/liliachebili/lpe-sandbox/<composant>:<SHA du commit>`.

Pour activer la configuration, committer et pousser ces fichiers depuis la branche souhaitée, puis consulter **Actions → Pipeline LPE**. Le lancement manuel apparaît une fois le workflow présent sur la branche par défaut. Le dépôt GitHub doit avoir pour racine le dossier contenant `pom.xml`, `compose.yaml` et `.github/`, pas le dossier de travail parent.

Les variables/secrets et le projet SonarCloud sont déclarés configurés par l’utilisateur. Le premier run doit encore confirmer leur fonctionnement et les droits GHCR ; aucune protection de branche n’a été configurée par l’assistant. Aucun déploiement Kubernetes automatique n’est ajouté ; le déploiement manuel documenté reste la cible.

## Validation et limites

Voir [le rapport du 10 décembre](experimentation/CI_GITHUB.md). Une validation locale ne prouve pas une exécution GitHub, une connexion SonarQube, un scan réussi ou une publication GHCR.

Références : [workflows réutilisables GitHub](https://docs.github.com/en/actions/how-tos/reuse-automations/reuse-workflows), [publication d’images](https://docs.github.com/en/actions/tutorials/publish-packages/publish-docker-images).
