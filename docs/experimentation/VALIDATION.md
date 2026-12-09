# Validation du MVP — 8 décembre 2026

## Résultats effectivement obtenus

Environnement : Windows, PowerShell, JDK 21.0.1 (compilation avec cible Java 17), Maven 3.9.9 installé uniquement dans le dossier d’outils local, Node 20.11.1, npm 10.2.4. Aucun changement de configuration système. L’exécution de Node et certains accès Java ont nécessité une autorisation d’exécution hors sandbox Windows.

| Vérification | Résultat observé | Limite |
| --- | --- | --- |
| `mvn verify` | BUILD SUCCESS ; JAR Spring Boot généré ; rapport JaCoCo généré | Dépendances locales, pas de pipeline distant |
| `AnnonceTest` | 3 tests réussis, 0 échec/erreur/ignoré | Règles du domaine uniquement |
| `AnnonceApiIT` | 4 tests réussis, 0 échec/erreur/ignoré | API + migration Flyway + H2 en mode PostgreSQL ; JwtDecoder simulé |
| `SecurityJwtIT` | 5 tests réussis, 0 échec/erreur/ignoré | Vrai décodeur JWT et serveur JWKS local ; pas une instance Keycloak |
| `npm test` | 5 tests React réussis | DOM simulé jsdom, API et authentification simulées |
| `npm run build` | Build Vite réussi, fichiers dans `frontend/dist/` | Ne démontre pas le démarrage Nginx/Docker |

Total : **17 tests locaux réussis** (12 Java, 5 React). Les tests d’intégration Java s’exécutent à l’étape `verify`, pas avec `mvn test` seul. Les classes de test ont été écrites pour le MVP ; elles ne sont pas les trois tests historiques du bac à sable.

Le cycle `mvn verify` observé s’est terminé le 8 décembre 2026 à 12:01 (Europe/Paris). Un assemblage final `mvn -DskipTests package` a ensuite réussi avec la configuration de disponibilité incluant la base de données ; ce dernier assemblage ne réexécute pas les tests. Rapports détaillés : `api/annonces-service/target/surefire-reports/`, `target/failsafe-reports/`, `target/site/jacoco/`. Ces artefacts sont générés et ignorés par Git ; ce compte rendu est la trace documentaire versionnable.

Contrôles complémentaires réussis : parsing YAML de Compose, GitLab CI, Prometheus et des cinq documents Kubernetes ; parsing JSON du realm et vérification de PKCE/variables de mots de passe ; résolution des liens de documentation active. Ces contrôles syntaxiques ne remplacent pas une validation par les moteurs Docker/GitLab/Kubernetes.

Le fichier `.env` local a été généré. Un second lancement de `scripts/init-local.mjs` a conservé exactement son contenu (comparaison d’empreintes, sans affichage des secrets). Le serveur Vite a répondu HTTP 200 sur le port 5173 ; il a été arrêté après vérification. La réponse HTTP ne constitue pas un contrôle visuel.

Les parcours vérifiés couvrent : rejet des données incomplètes, limites de longueur, normalisation des textes, publication, liste persistée, filtre, refus aux visiteurs/comptes sans rôle, refus de retrait au membre, retrait logique, audit du premier retrait, répétition idempotente et pagination bornée. Les tests JWT réels acceptent une signature valide et refusent les mauvaises signatures, audience, émetteur et expiration. Les tests React couvrent visiteur, filtrage, publication, confirmation du retrait et conservation du formulaire après erreur.

## Limites observées

- Docker n’est pas disponible dans le PATH et aucune installation Docker n’a été trouvée à l’emplacement habituel. La pile Compose n’a pas été exécutée.
- PostgreSQL réel, import du realm, connexion PKCE dans un navigateur et rafraîchissement/déconnexion Keycloak restent à valider ensemble.
- L’outil de navigateur a renvoyé « The browser access host is unavailable ». Aucun contrôle visuel desktop/mobile ni audit d’accessibilité réel n’est attesté. Les styles responsive, libellés, focus et dialogues sont écrits et les interactions sont testées en jsdom.
- Aucun pipeline GitLab, serveur SonarQube, scan Trivy, publication d’image, cluster Kubernetes ou collecte Prometheus n’a été exécuté dans cette session.
- Aucune mesure de charge, de disponibilité ou de conformité RGAA n’est produite. Le nombre de tests ne remplace pas les quatre indicateurs du projet.

## Reproduire les tests

Depuis la racine du monorepo :

```powershell
mvn verify
cd frontend
npm ci
npm test
npm run build
```

Dans cet espace de travail uniquement, Maven a été appelé par `../.tools/apache-maven-3.9.9/bin/mvn.cmd`, avec `-Dmaven.repo.local=../.tools/m2` pour garder le cache dans le dossier de travail. Cette installation locale ne fait pas partie du produit.

Pour vérifier l’intégration sur PostgreSQL réel, démarrer une base de test séparée et définir `TEST_DATABASE_URL`, `TEST_DATABASE_USER`, `TEST_DATABASE_PASSWORD` avant `mvn verify`. Ne jamais pointer les tests vers une base contenant des données à conserver : les tests d’intégration nettoient la table des annonces. Le pipeline fourni utilise une base éphémère dédiée.

## Protocole d’acceptation sur la pile réelle — à exécuter

1. Relever versions Docker/Compose, images, système et commit. Générer `.env`, lancer `docker compose up --build -d`, relever l’état des services et les erreurs éventuelles sans secrets.
2. Ouvrir http://localhost:3000. Vérifier qu’un visiteur doit se connecter et que l’API sans jeton renvoie 401.
3. Se connecter comme `membre` via Keycloak. Publier un DON puis un TROC. Vérifier titre, description, filtre et pagination. Vérifier le refus d’une saisie vide et d’une publication invalide envoyée à l’API.
4. Vérifier que le membre n’a pas de bouton de retrait et qu’un appel DELETE authentifié avec son rôle reçoit 403.
5. Se déconnecter, se connecter comme `moderateur`, annuler une première confirmation de retrait (annonce conservée), puis confirmer. Attendre 204 côté API et disparition de la liste.
6. Redémarrer les services sans supprimer les volumes. Vérifier persistance des annonces actives et du retrait. Relever les erreurs d’authentification éventuelles et vérifier l’audience `lpe-api` et les rôles sans copier les jetons dans les preuves.
7. Vérifier clavier, focus, ouverture/fermeture des dialogues, messages d’erreur et affichage mobile. Ne pas conclure à une conformité RGAA sur cette seule vérification.
8. Activer le profil `observability`, vérifier la cible Prometheus et les séries de requêtes. Préparer séparément le profil de charge et le scénario de disponibilité.

Pour chaque étape : date, résultat attendu, résultat observé, réussite/échec, preuve expurgée, anomalie, correction et décision. Les résultats restent à renseigner, sans préremplir des succès.

## Suite DevSecOps

Configurer les variables GitLab/SonarQube et le runner décrits dans `docs/architecture/ARCHITECTURE.md`. Exécuter un pipeline valide puis un scénario contrôlé de Quality Gate en échec, et vérifier que l’image n’est pas publiée. Conserver les rapports de tests, couverture et scan. Adapter le modèle Kubernetes, vérifier HTTPS et exécuter les mesures uniquement après un déploiement réel.
