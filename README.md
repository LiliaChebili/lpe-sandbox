# La Petite Maison de l’Épouvante

Un cabinet d’annonces de **dons et de trocs**, pour donner une seconde vie aux objets d’horreur et de fantastique.

MVP : connexion Keycloak, annonces de dons/trocs et espace **Mon profil** (nom affiché, biographie, ville). Deux services Spring Boot disposent chacun de leur base PostgreSQL, avec une interface React. Les annonces retirées disparaissent de la liste ; leur trace reste en base.

**État de validation :** tests et build locaux documentés dans [le rapport](docs/experimentation/VALIDATION.md). Le premier démarrage Compose et les réponses HTTP du frontend/Keycloak ont été vérifiés. Les résultats de la nouvelle version avec profils sont consignés dans [le rapport utilisateurs](docs/experimentation/UTILISATEURS.md). Le pipeline distant et Kubernetes restent non exécutés.

## Démarrer avec Docker Compose

Prérequis : Docker avec Compose v2 en fonctionnement et Node 20.11+ pour générer les mots de passe locaux. Exécuter depuis ce dossier, celui contenant `compose.yaml` :

```powershell
node scripts/init-local.mjs
docker compose up --build -d
docker compose ps
```

Ouvrir **http://localhost:3000** après le démarrage des services. Utiliser `localhost`, pas `127.0.0.1`, pour respecter les URI Keycloak autorisées.

Cliquer sur **Se connecter**. Deux comptes locaux sont importés :

| Identifiant | Mot de passe local dans `.env` | Droits |
| --- | --- | --- |
| `membre` | `LPE_MEMBER_PASSWORD` | Consulter, filtrer, publier |
| `moderateur` | `LPE_MODERATOR_PASSWORD` | Mêmes droits et retrait d’annonces |

Le script génère des valeurs aléatoires sans les afficher et conserve toutes les valeurs existantes ; il ajoute seulement les variables manquantes. Consulter ce fichier localement ; ne pas le partager. L’administrateur Keycloak est `admin`, avec `KEYCLOAK_ADMIN_PASSWORD`, sur http://localhost:8080.

Le realm est importé seulement s’il n’existe pas encore. Modifier `.env` après la première initialisation ne change pas les mots de passe déjà enregistrés dans PostgreSQL ou Keycloak. Pour les changer, utiliser les procédures propres à ces services, sans effacer les volumes.

```powershell
# Suivre les journaux si le premier lancement est lent
docker compose logs -f annonces-service keycloak
# Arrêter en conservant les données
docker compose down
# Activer la collecte de métriques optionnelle
docker compose --profile observability up -d
```

Prometheus est alors accessible sur http://localhost:9090. Le port 8082 de l’API reste interne au réseau Compose. Le premier démarrage télécharge les images et dépendances ; la liste est vide jusqu’à votre première publication.

## Essayer le parcours métier

1. Se connecter comme `membre`, publier un titre, une description et un type Don ou Troc.
2. Vérifier l’apparition dans la liste et les filtres. Un formulaire incomplet doit être refusé.
3. Se déconnecter, puis se connecter comme `moderateur` et confirmer le retrait.
4. Vérifier que l’annonce a disparu. Le membre ne voit pas le bouton de retrait et l’API refuse aussi l’opération à son rôle.

5. Ouvrir **Mon profil**, renseigner le nom affiché, la biographie et la ville, puis enregistrer. Fermer et rouvrir pour relire les données sauvegardées. Les profils sont privés ; le nom affiché ne modifie pas l’identifiant Keycloak ni la liste des annonces.

Pour mettre à jour une installation existante, relancer `node scripts/init-local.mjs` avant Compose : cela ajoute `USERS_POSTGRES_PASSWORD` sans changer les mots de passe existants. Ne pas supprimer les volumes.

Le MVP ne propose pas encore de messagerie, de contact privé ou de transaction. Ne pas mettre de coordonnées personnelles dans les descriptions.

## Développer et tester

Java cible **17**, Spring Boot **3.5.8**, Maven **3.9.9** ; Node **20.11+** (image Docker Node 22). Les dépendances npm sont verrouillées.

```powershell
# À la racine : tests unitaires, intégration et couverture
mvn verify
# Frontend
cd frontend
npm ci
npm test
npm run build
```

`mvn test` exécute seulement les tests unitaires. Les classes `*IT` sont lancées par `mvn verify`. Les tests locaux utilisent H2 ; les tests de la CI sont configurés pour PostgreSQL. Le rapport JaCoCo est dans `api/annonces-service/target/site/jacoco/index.html`.

Pour le développement avec rechargement du front, démarrer PostgreSQL et Keycloak avec `docker compose up -d postgres keycloak`. Dans un terminal PowerShell, renseigner `DATABASE_PASSWORD` avec la valeur `POSTGRES_PASSWORD` de votre `.env` local, puis :

```powershell
mvn -pl api/annonces-service spring-boot:run
```

Dans un second terminal :

```powershell
cd frontend
npm ci
npm run dev
```

Ouvrir http://localhost:5173. Vite transmet `/api` à l’API sur `127.0.0.1:8081`. Si l’API Docker est déjà lancée, l’arrêter avant le lancement Maven pour libérer 8081. Le fichier `.env` Compose n’est pas chargé automatiquement par Spring Boot hors Docker.

## Organisation

```text
api/annonces-service/  Annonces, persistance, permissions, tests
api/utilisateurs-service/ Profils privés, persistance, permissions, tests
frontend/             React, Vite, tests, Nginx et Dockerfile
infra/keycloak/       Realm, client PKCE, rôles et comptes locaux
infra/prometheus/     Collecte des métriques
infra/kubernetes/     Modèle à adapter, pas de cluster déployé
docs/architecture/    Architecture et contrat API
docs/experimentation/ Protocole et résultats réels
docs/history/         Contexte avant MVP
experiments/sandbox/  Code initial conservé, hors build racine
compose.yaml          Pile locale avec volumes persistants
.github/workflows/    GitHub Actions : pipeline et workflows par composant
```

Le bac à sable initial est conservé, sans remplacer le service métier. Sa commande de modération de démonstration n’appartient pas à la nouvelle API.

## Livraison et contexte

Flux de contribution : `feature/<fonctionnalite>` issue de `dev` → PR vers `dev` → PR de `dev` vers `main`. Une seule branche regroupe le code, les tests, les migrations et la documentation d’une fonctionnalité cohérente. Les corrections de cette fonctionnalité restent sur la même branche jusqu’à la fusion ; les fonctionnalités indépendantes restent séparées.

La CI GitHub Actions enchaîne annonces → utilisateurs → frontend, avec tests, construction Docker et scan Trivy pour chaque composant. Elle se déclenche sur chaque PR vers `dev` ou `main`, puis à chaque nouveau commit de la PR. Le push sur `main` conserve la livraison après fusion ; les simples pushes sur `dev` ou une branche de fonctionnalité sans PR ne déclenchent pas la CI. Sur `main` hors PR, le Quality Gate SonarQube précède la publication des trois images dans GHCR. L’utilisateur confirme le 11 décembre 2026 la configuration des variables et du secret SonarCloud. Le workflow transmet la clé projet et la clé d’organisation ; aucune exécution distante n’est encore attestée. Voir [les fichiers, l’ordre et la configuration CI](docs/CI.md).

- [Contexte et avancement](docs/PROJECT_CONTEXT.md)
- [Instructions de développement](AGENTS.md)
- [Architecture, API et paramètres CI](docs/architecture/ARCHITECTURE.md)
- [Protocole et résultats](docs/experimentation/VALIDATION.md)
- [Préparation du déploiement Kubernetes](infra/kubernetes/README.md)

Compose en HTTP sur localhost est réservé au développement. Le déploiement de démonstration HTTPS, les mesures de charge, l’audit d’accessibilité et le plan de remédiation restent à réaliser.
## Service utilisateurs

API locale : `http://localhost:8083/api/utilisateurs/me` (GET/PUT avec jeton). Base locale : port 5433, base `utilisateurs`, utilisateur `lpe_users`. Métriques internes : 8084. Les secrets, jetons et données de profil ne sont pas publiés dans les journaux.

Développement sans conteneur applicatif : démarrer `docker compose up -d utilisateurs-db keycloak`, définir `DATABASE_PASSWORD` à la valeur locale de `USERS_POSTGRES_PASSWORD` dans un terminal dédié, puis lancer `mvn -pl api/utilisateurs-service spring-boot:run`. Vite route les profils vers 8083 et les annonces vers 8081.

Tests ciblés : `mvn -pl api/utilisateurs-service -am verify` ou `mvn -pl api/annonces-service -am verify`. La CI exécute les deux modules sur deux bases PostgreSQL de test séparées.
