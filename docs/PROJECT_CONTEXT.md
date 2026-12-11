# Contexte du projet — La Petite Maison de l’Épouvante

Le 11 décembre 2026, l’utilisateur confirme les prérequis manuels GitHub/SonarCloud réalisés : organisation `liliachebili`, projet `LiliaChebili_lpe-sandbox`, token et variables. Le workflow lit et transmet désormais `SONAR_ORGANIZATION` via `sonar.organization`. Le pipeline séquentiel, Java 17 et l’analyse sur main hors PR sont conservés ; l’exemple autonome fourni n’est pas ajouté comme second pipeline. Les réglages distants sont déclarés réalisés, sans preuve d’analyse distante à ce stade.

État au **11 décembre 2026**, après le raccordement du workflow à SonarCloud. Racine actuelle : `C:/Users/lilia/Downloads/lpe-sandbox/lpe-sandbox/`. Dépôt GitHub confirmé : `LiliaChebili/lpe-sandbox`, branches main et dev indiquées par l’utilisateur ; branche locale constatée dev. Aucune exécution distante de la nouvelle CI ni environnement cloud déployé n’est confirmé.

## Origine et autorisation

Le document fourni `TRANSFERT_CONTEXTE_LPE.md` résumait les décisions historiques. La première centralisation a été conservée dans [l’historique avant MVP](history/PROJECT_CONTEXT-before-mvp.md), avec le backlog, la grille d’évaluation détaillée et les sources citées. Les anciens PDF et photos ne sont pas directement disponibles dans cette session : leur contenu est connu par ce transfert.

L’utilisateur a ensuite demandé de créer le MVP selon l’arborescence validée et donné carte blanche pour éditer le dossier actuel. Le code original est conservé dans `experiments/sandbox/`. Le README proposé précédemment est désormais un document historique, remplacé par le README actif. Cette demande autorise les modifications locales ; elle ne constitue pas un déploiement distant.

## Objectifs et périmètre

Entreprise fictive spécialisée dans l’horreur et le fantastique : magasins, site vitrine et fanzine, avec un SI hétérogène échangeant notamment par CSV. Le produit global envisage boutique, achats, fanzine, abonnements, dons/trocs, modération, recommandations, notifications, chat et éditorial. L’accessibilité RGAA et la sécurité sont des exigences ; un hébergement européen est préféré mais non provisionné. Studio Ordinaire est un projet distinct.

Le périmètre initial couvre les annonces de dons et de trocs ; il est étendu sur demande explicite aux profils privés :

| Parcours | Critère | Mise en œuvre |
| --- | --- | --- |
| Publication | Membre connecté, titre et description obligatoires, type DON/TROC, annonce valide visible | API, validations et formulaire écrits |
| Consultation | Annonces actives, dons et trocs distingués, annonces retirées masquées | Liste persistée, filtres et pagination écrits |
| Modération | MODERATEUR autorisé à retirer ; membre refusé par l’API | Contrôle serveur et retrait logique audité écrits |

Les tests locaux de ces parcours ne remplacent pas leur validation sur la pile réelle. Boutique, paiement, chat, recommandations et notifications restent hors V1 ; aucun contact privé ou déroulement du troc n’est ajouté au MVP.

## Architecture et décisions

| Décision | Statut conservé / réalisation |
| --- | --- |
| Microservices dans un monorepo | Acté ; un premier service sous `api/annonces-service/` |
| Publication, consultation et modération dans le même service | Retenu V1 et implémenté |
| React, Java/Spring Boot, PostgreSQL | Base de travail implémentée dans les sources et configurations |
| Keycloak, validation JWT et permissions dans l’API | Acté ; realm/client/rôles et sécurité écrits |
| Compose à la racine ; Dockerfile auprès des composants | Direction retenue, fichiers créés |
| Kubernetes, Ingress HTTPS, déploiement manuel | Cible conservée ; modèle et procédure préparés, rien déployé |
| Prometheus | Collecte préparée dans un profil Compose optionnel |
| GitHub Actions, SonarQube, Quality Gate avant publication | GitLab remplacé sur instruction explicite du 10 décembre ; workflows par composant, orchestration séquentielle et publication GHCR préparés |
| Gateway si second service ou besoin transversal | Option ouverte ; second service utilisateurs ajouté sur demande ; gateway non ajoutée |

Précisions d’implémentation sous l’autorisation MVP : Keycloak dans Compose avec sa propre base, client public `lpe-web`, deux comptes locaux, pagination de 12 (maximum 50), consultation réservée aux membres/modérateurs, retrait logique avec date et acteur, migrations Flyway et JPA. Le modérateur peut aussi publier. Trivy est retenu dans le pipeline préparé avec blocage HIGH/CRITICAL. Ces précisions ne remplacent aucune technologie déjà validée.

Les couches du service suivent le plan : `web`, `application`, `domain`, `persistence`, `security`. Les entités du petit MVP portent les annotations JPA ; aucune architecture hexagonale stricte n’avait été validée. [Schémas et contrat API](architecture/ARCHITECTURE.md).

## Technologies et versions

| Composant | Version/configuration |
| --- | --- |
| Java / Spring Boot | Cible 17 ; parent 3.5.8 inchangé ; vérification locale sous JDK 21.0.1 |
| Maven | 3.9.9 utilisé localement et dans les images de build ; pas de wrapper |
| React / React DOM | 19.3.1 |
| Vite / Vitest | 6.4.6 / 3.2.7 ; compatible avec Node local 20.11.1 |
| Keycloak JS / serveur | 26.2.5 / image 26.8.2 |
| PostgreSQL | Image 17.7-alpine ; H2 uniquement pour les tests locaux par défaut |
| Nginx / Node de build | Images 1.28-alpine / 22-alpine |
| Prometheus / Trivy | Images v3.5.0 / 0.76.2 |
| Flyway, JPA, Spring Security, JUnit, Mockito | Versions gérées par Spring Boot |
| JaCoCo | 0.8.13 |
| SonarQube | SonarCloud choisi ; seuils à vérifier ; scanner Maven 5.0.0.4389 préparé |

Les images non construites n’ont pas été validées dans Docker ici. Les versions verrouillées ne constituent pas une garantie d’absence de vulnérabilité : le scan reste à exécuter. Les conditions commerciales et coûts d’hébergement restent à vérifier au moment de provisionner.

## Organisation courante

```text
lpe-sandbox/
├── AGENTS.md, README.md, pom.xml
├── compose.yaml, .env.example, .gitignore
├── .github/workflows/ (pipeline, composants, build/scan, qualité, publication)
├── api/annonces-service/
│   ├── Dockerfile, pom.xml
│   └── src/main/ et src/test/
├── frontend/
│   ├── Dockerfile, nginx.conf.template, package.json, package-lock.json
│   └── src/
├── infra/keycloak/, infra/prometheus/, infra/kubernetes/
├── scripts/init-local.mjs
├── docs/architecture/, docs/experimentation/, docs/history/
└── experiments/sandbox/ (fichiers initiaux conservés)
```

## Avancement et preuves

**Réalisé dans les fichiers :** monorepo, parcours métier API/React, migration SQL, sécurité JWT, comptes Keycloak déclarés sans secrets fixes, Compose, images définies, observabilité optionnelle, tests, pipeline et modèle Kubernetes, documentation.

**Vérifications locales :** consulter [VALIDATION.md](experimentation/VALIDATION.md), seule référence pour les commandes, nombres de tests, résultats et limites observés. Un fichier écrit ou une configuration préparée n’est pas une preuve d’exécution.

**État de la pile réelle :** Docker est désormais disponible. Le premier démarrage des cinq conteneurs et les réponses HTTP 200 du frontend/Keycloak ont été constatés ; l’utilisateur a confirmé le fonctionnement. L’extension profils et ses tests sont documentés dans `experimentation/UTILISATEURS.md`. Les preuves historiques d’absence de Docker dans VALIDATION.md décrivent seulement la première session.

**À faire :** valider par une première exécution les variables/secrets GitHub Actions et SonarCloud déclarés configurés, vérifier les droits GHCR et lancer les workflows ; prouver le Quality Gate et le scan ; adapter puis déployer sur un cluster avec HTTPS ; mesurer charge/disponibilité ; auditer sécurité/accessibilité ; finaliser remédiation, compétences, formation et soutenance.

**Évolution utilisateurs livrée localement :** 49 tests distincts réussis (16 annonces, 17 utilisateurs, 16 frontend). Les 33 tests Java ont aussi réussi sur deux bases PostgreSQL de validation séparées. Images utilisateurs/frontend construites, sept conteneurs démarrés, frontend HTTP 200, service profils disponible et routage API protégé vérifié. Le parcours connecté navigateur reste à essayer manuellement ; le pipeline distant et Kubernetes restent à faire. Voir le rapport dédié pour les détails et limites.

## Exigences d’évaluation

Évaluation individuelle « Superviser et assurer le développement des applications logicielles » : rôle Lead Developer, au moins une fonctionnalité métier opérationnelle, oral de 20 minutes puis 15 minutes d’échanges.

1. Protocole reproductible démontrant les interactions entre technologies, versions, difficultés et limites ; des tests unitaires seuls ne suffisent pas.
2. POC lançable et utilisable, validant les points clés de l’architecture.
3. Parcours métier conforme au backlog et critères d’acceptation.
4. Schéma CI/CD et pipeline réellement exécuté, contrôles de sécurité documentés.
5. POC dans un environnement orchestré/cloud, démonstration de disponibilité et montée en charge.
6. Au moins quatre indicateurs mesurés et interprétés, associés à des améliorations de dette technique.
7. Stratégie de test formalisée ; au moins deux types réussis dans le pipeline.
8. Risques critiques priorisés, remédiation justifiée, au moins deux bonnes pratiques intégrées ; HTTPS, authentification, autorisation et scan demandés.
9. Compétences de l’équipe fictive, besoins d’expertise, au moins une formation détaillée avec mise en pratique.
10. Schémas lisibles et démo répétée ; lancer le test de charge pendant l’oral. Vidéo de secours évoquée, non réalisée.

Indicateurs retenus : pourcentage de critères métier validés, p95 de la liste à charge définie, nombre de nouveaux problèmes de maintenabilité SonarQube, taux d’erreur pendant un redémarrage contrôlé. La couverture est complémentaire. Aucun seuil de performance, chiffre de charge ou résultat de disponibilité n’est inventé.

## Décisions encore ouvertes

GitHub et GHCR retenus, runners GitHub ubuntu-24.04 configurés dans les workflows ; droits effectifs GHCR, seuils et fonctionnement SonarCloud à vérifier ; cluster, région, DNS/TLS et stratégie de haute disponibilité ; outil et profil de charge, cibles des quatre mesures ; responsables des tests et détails de la formation ; implémentation d’une éventuelle gateway. Les secrets réels et noms d’images publiées ne sont pas fixés dans le dépôt.

## Reprise conseillée

Organisation validée le 11 décembre : chaque nouvelle fonctionnalité part d’une branche issue de dev et rejoint dev par PR ; dev rejoint main par PR. Limiter le nombre de branches en regroupant dans une même fonctionnalité livrable API, interface, tests, migrations, documentation et corrections de revue. Pas de branche par fichier ou micro-tâche, ni de mélange de fonctionnalités sans rapport. La CI est déclenchée pour les PR vers dev/main et leurs mises à jour ; le push main conserve la livraison. Aucun changement de branche ni publication distante effectué pour cette mise à jour des règles.

Démarrer la pile selon le README, exécuter le protocole métier et noter les résultats. Puis activer le pipeline distant et prouver le Quality Gate. Ensuite seulement préparer le déploiement HTTPS, les mesures et la soutenance. Conserver les preuves sans mots de passe ni jetons.
## Extension validée : gestion des profils et tests obligatoires

L’utilisateur demande un nouveau service de gestion des utilisateurs et des tests pour chaque nouveau service, y compris les annonces. `api/utilisateurs-service/` fournit GET/PUT `/api/utilisateurs/me`, pour consulter et enregistrer son propre nom affiché (1–80), sa biographie (0–1000) et sa ville (0–100). Le premier GET renvoie un profil vide sans créer de ligne. Le PUT crée ou met à jour le profil associé au sujet JWT. Le service refuse les champs inconnus (identité, rôles, email) et n’expose aucun annuaire ni profil public.

Keycloak reste responsable des comptes, mots de passe, emails de connexion et rôles. Aucune duplication de comptes ni synchronisation administrative n’est introduite. Le profil dispose d’une base et d’un utilisateur PostgreSQL distincts ; les annonces n’appellent pas ce service. Une indisponibilité du profil ne bloque pas la consultation des annonces.

Nginx et Vite routent les deux préfixes API ; une nouvelle gateway n’est pas nécessaire à ce stade. Compose, Dockerfiles, CI, collecte Prometheus et modèles Kubernetes sont étendus. Les tests couvrent les deux services et l’interface ; leur exécution est désormais une règle permanente dans AGENTS.md. [Résultats et protocole](experimentation/UTILISATEURS.md).

## CI GitHub Actions — correction du 10 décembre 2026

Le dépôt est sur GitHub, contrairement à la préparation GitLab historique. Un workflow réutilisable est créé pour chaque composant ; `pipeline.yml` impose annonces → utilisateurs → frontend. Chaque composant est testé puis son image construite et scannée. Sur main hors PR seulement, SonarQube valide les deux modules Java avant les publications GHCR séquentielles. Depuis la règle du 11 décembre, les déclenchements couvrent les PR vers main/dev et leurs mises à jour ; les pushes main conservent la livraison après fusion. Les simples pushes dev et feature sans PR ne déclenchent plus la CI. Le fichier GitLab initial est conservé dans `history/gitlab-ci-before-github.yml`, sans rôle dans la CI active.

Sept workflows validés par actionlint, 16 tests frontend réussis avec génération JUnit. Aucun push, changement de branche, scan distant ni publication effectué. Le dépôt local était sur dev lors de l'inspection. [Configuration CI](CI.md) et [rapport de vérification](experimentation/CI_GITHUB.md).
