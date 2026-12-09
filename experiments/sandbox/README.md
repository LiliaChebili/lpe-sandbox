# Petite Maison de l'Épouvante — bac à sable

Objectif : vérifier la séparation des droits entre membre et modérateur avant de développer les annonces.

## Démarrage local

Prérequis : JDK 17 ou supérieur, Maven et Keycloak. Depuis ce dossier, lancer les tests avec `mvn test`, puis l'API avec `mvn spring-boot:run`. L'API écoute uniquement sur 127.0.0.1:8081 pour ce bac à sable.

## Configuration Keycloak

Créer le realm `lpe`, les rôles `MEMBRE` et `MODERATEUR`, et un utilisateur de test pour chaque rôle. Configurer un client OpenID Connect pour le client de test, avec Authorization Code et PKCE S256, en déclarant son URI de redirection exacte. Ajouter un mapper de rôles du realm vers la claim multivaluée `lpe_roles` et un mapper d'audience `lpe-api`, tous deux actifs dans le jeton d'accès. Utiliser le flux navigateur de ce client pour obtenir un jeton de chaque compte. Si l'URL de Keycloak diffère, régler `LPE_ISSUER_URI` sur l'émetteur exact.

Le test de bout en bout utilise GET http://127.0.0.1:8081/api/demo/moderation. Sans jeton, attendre 401. Avec un jeton d'accès du membre, attendre 403. Avec celui du modérateur, attendre 204. Présenter les jetons via l'en-tête Authorization: Bearer, sans les consigner dans les résultats.

Les tests Maven vérifient les autorisations avec un décodeur simulé. Le test avec Keycloak réel reste distinct et vérifie aussi la configuration de l'émetteur, de l'audience et de la signature.

## Preuves à consigner

Noter la date, les versions utilisées, les statuts réellement obtenus, les écarts et la décision sur l'intégration. Étape suivante : brancher les tests et la couverture au pipeline SonarQube et vérifier l'effet du Quality Gate.