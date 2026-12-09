# Instructions permanentes — La Petite Maison de l’Épouvante

## Reprise du contexte

Lire `docs/PROJECT_CONTEXT.md`, puis `README.md` et les fichiers concernés avant toute intervention. Cette racine contient le projet Maven ; elle est actuellement imbriquée dans le dossier de travail. Utiliser ce dossier pour les prochaines sessions sur le projet. Ces fichiers ne rendent pas le contexte accessible à une conversation sans accès au projet.

Le code et les rapports réels établissent ce qui est réalisé. Distinguer décisions actées, directions retenues, bases de travail et options ouvertes. Un objectif, une dépendance ou un fichier compilé ne prouve pas une fonctionnalité opérationnelle ni un test réussi. Signaler les divergences sans changer les décisions validées.

## Périmètre et architecture

- V1 : publication, consultation et retrait par modération d’annonces de dons et de trocs. Boutique, paiement, fanzine, chat, recommandations et notifications sont hors V1. Studio Ordinaire est distinct.
- Architecture actée : microservices dans un monorepo. Premier service `api/annonces-service/` ; publication, consultation et modération restent ensemble. Aucun autre service n’est engagé.
- Base de travail : React, Java/Spring Boot et PostgreSQL. Keycloak est acté pour l’identité et les rôles ; l’API applique les permissions.
- Direction locale : Compose à la racine, Dockerfile auprès de chaque composant construit, pas de dossier `docker/` distinct retenu. Mode local de Keycloak encore ouvert.
- Démonstration cible : Kubernetes, Ingress HTTPS, déploiement manuel documenté de l’image publiée. Prometheus est la base de travail pour les métriques.
- Gateway optionnelle si un second service ou un besoin commun le justifie. Spring Cloud Gateway reste une option.
- Cette architecture est une cible, pas l’état du bac à sable.

## Organisation et conventions

Le code actuel utilise `pom.xml` et `src/` à la racine, package `fr.petitemaison`. La migration vers le monorepo reste à effectuer ; ne pas déplacer de code dans une tâche de documentation.

Dans le futur service, le package prévu est `fr.petitemaison.annonces` : `web` porte les routes, `application` les cas d’utilisation, `domain` les modèles et règles, `persistence` PostgreSQL et `security` les jetons et permissions. Chaque service possède code, tests et build.

Préserver la cible Java 17 et le parent Spring Boot 3.5.8 du POM, sauf changement autorisé. Ne pas inventer les versions manquantes. Suivre le style du code existant et documenter en français. Aucune convention de branches, de commits ou de formatage automatisé n’est encore validée.

## Sécurité et expérimentation

- Conserver le contrat du bac à sable pendant l’expérimentation : API sans session, `127.0.0.1:8081`, variable `LPE_ISSUER_URI`, défaut `http://localhost:8080/realms/lpe`, audience `lpe-api`.
- Claim multivaluée `lpe_roles`, préfixe `ROLE_`, rôles `MEMBRE` et `MODERATEUR`.
- `GET /api/demo/moderation` vérifie uniquement le droit de modérer ; il ne retire aucune annonce. Les autres routes sont refusées.
- Keycloak : Authorization Code avec PKCE S256 et URI de redirection exacte. Les permissions doivent être contrôlées dans l’API.
- Ne pas enregistrer de secrets ni de jetons réels dans les fichiers ou preuves. Lors de la mise en place de Compose, prévoir `.env` local ignoré et `.env.example` sans secrets ; ils sont actuellement absents.

## Vérification et livraison

Depuis la racine Maven : `mvn test`, puis `mvn spring-boot:run` pour l’API avec Keycloak configuré. Aucun wrapper Maven n’est fourni.

Les trois tests MockMvc simulent le `JwtDecoder`. Ils ne démontrent ni la signature des jetons réels ni une configuration Keycloak fonctionnelle. Distinguer les résultats attendus 401/403/204 des résultats observés. Conserver date, versions, commandes, résultats et limites, sans secrets.

Pipeline cible : tests unitaires et d’intégration, couverture, SonarQube avec Quality Gate bloquant, construction et scan d’image, publication si les contrôles passent, puis déploiement manuel Kubernetes. Aucun pipeline n’est implémenté. Maintenir séparément les schémas d’architecture et de CI/CD. Ne pas inventer de seuils ni de mesures.

## Gestion des changements

- Ne supprimer aucun fichier existant.
- Présenter les modifications d’éléments existants avant application et attendre la validation de l’utilisateur, conformément à sa consigne de centralisation, sauf autorisation explicite ultérieure couvrant ces modifications.
- La feuille de route du transfert fournit du contexte ; elle n’autorise pas à développer, migrer ou déployer sans demande.
- Après une évolution autorisée, mettre à jour ou proposer, selon l’autorisation reçue, les statuts du contexte et les commandes du README.
- Distinguer réalisé, en cours, à faire et ouvert. Ne marquer « en cours » qu’un travail effectivement engagé.
