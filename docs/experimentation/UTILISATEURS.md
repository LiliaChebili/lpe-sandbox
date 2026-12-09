# Extension utilisateurs — vérifications du 8 décembre 2026

Demande : ajouter la gestion de profils et accompagner désormais chaque service de tests, y compris les annonces. La règle est enregistrée dans `AGENTS.md`.

## Périmètre des tests

- Annonces : conservation des tests existants ; ajout de pagination sans doublons/pages vides, description trop longue/type nul/JSON malformé, refus du retrait anonyme/identifiant invalide et identité de l’auteur issue du jeton malgré un corps falsifié.
- Utilisateurs : nom obligatoire et limites, normalisation, effacement des champs optionnels, absence de mutation partielle invalide, premier GET sans écriture, création/mise à jour persistée, isolation Alice/Bob, refus de routes arbitraires et de champs identité/rôles/email, accès anonyme ou sans rôle, accès du modérateur à son seul profil.
- JWT utilisateurs : signature valide, mauvaise signature, audience incorrecte, émetteur incorrect et expiration. Le décodeur est réel et les clés proviennent d’un serveur JWKS de test local.
- Interface : chargement, sauvegarde, fermeture sans sauvegarde, erreurs avec conservation de saisie, nouvelle tentative, nom vide ; vérification des routes HTTP, jetons et erreurs du client API ; non-régression des parcours annonces.

## Reproduction

```bash
# Depuis la racine du monorepo
mvn verify
# Ou un seul service
mvn -pl api/annonces-service -am verify
mvn -pl api/utilisateurs-service -am verify
# Interface
cd frontend
npm test
npm run build
```

H2 est utilisé par défaut pour les tests Java locaux. La CI est configurée avec deux instances PostgreSQL éphémères séparées. Les rapports Surefire, Failsafe et JaCoCo sont générés sous le `target/` de chaque service. Les jetons sont simulés dans les tests des contrôleurs ; les tests JWT dédiés utilisent des signatures réelles. Cela ne démontre pas à lui seul une connexion navigateur Keycloak.

## État de cette exécution

`mvn verify` a terminé avec **BUILD SUCCESS** pour les deux services. Résultats observés, zéro échec/erreur/test ignoré :

| Suite | Tests réussis |
| --- | ---: |
| Annonces : règles du domaine | 3 |
| Annonces : API et persistance | 8 |
| Annonces : JWT signés | 5 |
| Utilisateurs : règles du profil | 5 |
| Utilisateurs : API et isolation des profils | 7 |
| Utilisateurs : JWT signés | 5 |
| React : parcours annonces | 5 |
| React : profil | 5 |
| Client HTTP : routes et erreurs | 6 |
| **Total** | **49** |

Les rapports JaCoCo sont générés pour chaque module. Vérification Java sous JDK 21.0.1, cible 17, Maven 3.9.9 ; interface sous Node 20.11.1 et Vitest 3.2.7. La première exécution React a révélé deux expirations du délai de recherche DOM de 1 seconde sous charge : exécution limitée à un worker, attente asynchrone de 5 secondes, assertions conservées. La relance complète réussit.

Syntaxe YAML (Compose, CI, Prometheus et sept documents Kubernetes), JSON Keycloak et liens documentaires vérifiés. `docker compose config --quiet` a réussi. Le pipeline distant et le déploiement Kubernetes n’ont pas été exécutés.

Une seconde exécution complète des **33 tests Java sur PostgreSQL 17.7 réel** a également réussi, sans échec, erreur ni test ignoré, le 8 décembre à 17:57 (Europe/Paris). Bases de validation dédiées : `validation_annonces_8634c53d` et `validation_utilisateurs_8634c53d`, respectivement sur les ports 5432 et 5433. Les migrations Flyway et la validation Hibernate ont été exécutées sur ces bases, distinctes de `annonces` et `utilisateurs`. Aucune table contenant les données de l’application n’a été nettoyée. Les 16 tests frontend et le build Vite ont réussi séparément. Le total de tests distincts reste 49 ; les tests Java ont été exécutés sur deux moteurs.

La première construction Docker a échoué pendant `dependency:go-offline`, en tentant d’atteindre un dépôt S3 transitif indisponible. Les Dockerfiles utilisent désormais directement `package`, un cache BuildKit Maven et `infra/maven/settings.xml` pour résoudre les dépendances depuis Maven Central. Ce changement ne modifie pas les versions des bibliothèques ni les contrôles de tests.

## Vérification de la pile locale

Les images `lpe-utilisateurs-service` et `lpe-frontend` ont été construites avec succès après correction du téléchargement Maven. Les sept conteneurs Compose sont démarrés ; les conteneurs des annonces, de Keycloak et leurs volumes existants ont été conservés. Le frontend a été recréé avec le nouveau bundle.

Contrôles observés : `nginx -t` valide, frontend HTTP 200, disponibilité du service profils HTTP 200 avec `status: UP` (incluant sa base PostgreSQL), chargement du service et migration Flyway sans erreur. Les profils et annonces via Nginx refusent les requêtes sans jeton avec HTTP 401. Le bundle servi contient la route du nouveau service. Le parcours connecté dans un navigateur n’a pas été automatisé dans cette reprise ; il reste à essayer avec le compte membre selon le protocole suivant. Les tests API couvrent les écritures et l’isolation sur PostgreSQL réel, avec jetons de test.

## Essai manuel du parcours connecté

1. Se connecter comme membre, ouvrir **Mon profil**, enregistrer un nom, une biographie et une ville.
2. Fermer puis rouvrir ; vérifier les valeurs sauvegardées et effacer un champ optionnel.
3. Vérifier le refus d’un nom vide et conserver la saisie lors d’une erreur réseau.
4. Se déconnecter et utiliser un autre compte : son profil doit être indépendant. Un modérateur n’a pas accès aux profils d’autrui.
5. Vérifier que les annonces restent consultables et modérables, indépendamment du profil.

Ne pas copier les mots de passe ou jetons dans les preuves. Les services existants et leurs volumes sont conservés ; l’initialisation ne fait qu’ajouter le secret absent de la nouvelle base.
