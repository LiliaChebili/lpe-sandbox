> Archive : proposition antérieure au MVP, désormais remplacée par le README à la racine. Ne pas utiliser pour démarrer la version courante.

# La Petite Maison de l’Épouvante

Projet pédagogique de Lead Developer : construire et déployer un POC d’annonces de dons et de trocs, avec publication, consultation et retrait par un modérateur.

**État au 8 décembre 2026 : seul le bac à sable de contrôle d’accès est écrit.** Il ne publie, ne liste et ne retire aucune annonce. React, PostgreSQL, le service métier, Compose, la CI/CD et Kubernetes restent à mettre en œuvre. Des fichiers compilés existent dans `target/`, sans rapport permettant de confirmer la réussite des tests.

## Se repérer

- [Instructions permanentes](AGENTS.md) : règles à lire avant toute intervention.
- [Contexte complet](docs/PROJECT_CONTEXT.md) : objectifs, décisions et options, backlog, schémas cibles, évaluation et avancement.
- `pom.xml` : `fr.petitemaison:bac-a-sable:0.1.0-SNAPSHOT`, Java 17, Spring Boot 3.5.8.
- `src/main/` : application Spring Boot, sécurité et configuration.
- `src/test/` : trois tests Spring Boot/MockMvc avec décodeur JWT simulé.
- `target/` : artefacts générés présents, sans preuve de test réussi.

La racine du projet est le dossier contenant ce README et le `pom.xml` (actuellement `lpe-sandbox/lpe-sandbox` depuis Downloads). L’organisation cible en monorepo est décrite dans le contexte ; `api/annonces-service/`, `frontend/` et `infra/` n’existent pas encore.

## Lancer le bac à sable

Prérequis : JDK 17 ou supérieur compatible avec le build et Maven installés. Aucun wrapper Maven n’est fourni. Keycloak est nécessaire pour l’essai réel, mais pas pour les tests avec décodeur simulé.

Depuis le dossier contenant `pom.xml`, dans PowerShell :

```powershell
java -version
mvn -version
mvn test
```

Ces commandes sont la procédure à exécuter ; leur réussite n’a pas été vérifiée lors de la centralisation documentaire.

Après configuration de Keycloak, lancer :

```powershell
mvn spring-boot:run
```

L’API écoute uniquement sur `http://127.0.0.1:8081`. Elle attend l’émetteur `http://localhost:8080/realms/lpe` et l’audience `lpe-api`. Si l’émetteur diffère, définir son URL exacte avant le lancement :

```powershell
$env:LPE_ISSUER_URI = 'http://localhost:8080/realms/lpe'
mvn spring-boot:run
```

Il n’existe encore ni interface web, ni base PostgreSQL, ni commande Compose à lancer.

## Configuration Keycloak à réaliser

Créer le realm `lpe`, les rôles `MEMBRE` et `MODERATEUR`, et deux utilisateurs de test distincts, un par rôle. Configurer un client OpenID Connect pour le client de test avec Authorization Code, PKCE S256 et une URI de redirection exacte.

Ajouter un mapper des rôles du realm vers la claim multivaluée `lpe_roles` et un mapper d’audience `lpe-api`, tous deux actifs dans le jeton d’accès. Obtenir les jetons par le flux navigateur du client de test. Le nom du client et son URI de redirection restent à fixer. Aucun export de realm ni installation Keycloak vérifiée n’est fourni.

## Vérifier les permissions

Appeler `GET http://127.0.0.1:8081/api/demo/moderation` :

| Cas | Statut attendu, à vérifier avec Keycloak réel |
| --- | --- |
| Sans jeton | `401` |
| Jeton d’accès du membre | `403` |
| Jeton d’accès du modérateur | `204` |

Présenter le jeton dans l’en-tête `Authorization: Bearer <jeton>`, sans le conserver dans les preuves. La route vérifie uniquement le droit d’accès ; elle ne retire aucune annonce. Les autres routes sont refusées par la configuration de sécurité.

Les trois tests Maven simulent le `JwtDecoder`. L’essai Keycloak réel reste distinct pour vérifier l’émetteur, l’audience et la signature.

## Cible et prochaines étapes

Architecture retenue : microservices en monorepo, avec un seul service métier initial pour les annonces. Base technique : React, Spring Boot et PostgreSQL ; Keycloak pour l’identité et les rôles. Compose est prévu en local, Kubernetes avec Ingress HTTPS pour la démonstration et Prometheus pour les métriques. La gateway reste optionnelle.

1. Valider les tests et l’intégration réelle Keycloak/Spring Boot.
2. Préparer la migration vers `api/annonces-service/` en préservant le bac à sable.
3. Intégrer tests, couverture et SonarQube, et prouver le blocage par le Quality Gate.
4. Construire le parcours métier V1, PostgreSQL, React et le lancement Compose.
5. Construire, scanner et publier les images, puis déployer manuellement sur Kubernetes.
6. Mesurer les indicateurs, auditer, prioriser les remédiations et préparer la soutenance.

Conserver pour chaque expérimentation la date, les versions, les étapes, les résultats attendus et constatés, les écarts et limites, sans secrets. Les choix encore ouverts et les exigences d’évaluation sont détaillés dans le contexte complet.
