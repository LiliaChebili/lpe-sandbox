# Contexte du projet — La Petite Maison de l’Épouvante

État documentaire au 8 décembre 2026. Ce document conserve le contexte et les décisions du fichier fourni `TRANSFERT_CONTEXTE_LPE.md`, confrontés aux fichiers locaux. Aucun nouveau choix technique n’est validé ici. Les étapes du transfert constituent une feuille de route, pas une autorisation de les exécuter.

## Repères et état vérifié dans cette session

Racine effective : `C:/Users/lilia/Downloads/lpe-sandbox/lpe-sandbox/`, dossier contenant le POM et le README. Le parent est le dossier de travail de cette session. Aucun dossier `.git` n’est présent dans ces deux dossiers ; aucun dépôt distant n’est confirmé.

| Statut | État au 8 décembre 2026 |
| --- | --- |
| Réalisé — code présent | Squelette Maven/Spring Boot, configuration JWT, endpoint de démonstration et trois tests MockMvc écrits. |
| Réalisé — documentation | Instructions `AGENTS.md` et ce contexte complet, dont backlog et schémas cibles. |
| En cours | Centralisation documentaire : proposition de remplacement du README dans `docs/README.proposed.md`, application en attente de validation. Aucun développement métier en cours n’est attesté. |
| À vérifier | Compilation reproductible, réussite des tests et intégration Keycloak réelle. Des fichiers `.class` existent, sans rapport attestant les résultats. Aucune commande Maven exécutée pendant cet audit documentaire. |
| À faire | Migration vers le monorepo cible, annonces, React, PostgreSQL, environnement local complet, pipeline, Kubernetes, métriques, audit et preuves de soutenance. |
| Ouvert | Paramètres et outils du § 7, sans changement de leur statut. |

Lire [AGENTS.md](../AGENTS.md) pour les règles et [README.md](../README.md) pour le démarrage. `README.proposed.md` est un brouillon destiné à remplacer le README à la racine après accord ; ses liens sont écrits pour cette destination.

Les sources historiques citées en fin de document (PDF, photos et anciens échanges) ne sont pas directement disponibles dans cette session. Leur contenu est rapporté par le transfert fourni, sans vérification indépendante.
**Lecture des statuts.** **Acté** désigne une demande explicite ou la direction de travail retenue dans les échanges. **Réalisé** désigne un fichier effectivement présent. **À faire** désigne un travail convenu mais non démontré. **Ouvert** désigne une proposition, un paramètre ou une option non validée. Les critères de l’école sont des **exigences**, indépendamment de l’état du code.

## 1. Contexte, périmètre et objectifs

La Petite Maison de l’Épouvante est une entreprise fictive spécialisée dans l’horreur et le fantastique. Elle dispose de magasins physiques, d’un site vitrine et d’un fanzine. Elle vise une plateforme avec boutique et suivi des achats, fanzine numérique et abonnements, dons et trocs entre particuliers, modération, recommandations, notifications, chat et publications éditoriales. Le cas prévoit une interface accessible selon le RGAA, accorde une grande importance à la sécurité et exprime une préférence pour un hébergement européen. Le SI existant est hétérogène et échange notamment des données via des fichiers CSV.

Pour l’évaluation individuelle « Superviser et assurer le développement des applications logicielles », l’étudiant joue le rôle de Lead Developer. Le minimum demandé est **une fonctionnalité métier opérationnelle**. Le travail couvre la structuration DevSecOps, une expérimentation reproductible, le développement et le déploiement d’un POC, puis son audit et un plan de remédiation. L’oral dure 20 minutes, suivies de 15 minutes d’échange.

**Périmètre de travail retenu pour la V1.** Espace d’annonces de dons et de trocs. La boutique, le paiement, le fanzine, le chat, les recommandations et les notifications appartiennent au contexte produit plus large. Ils ne font pas partie du parcours de V1 décrit ici. Le projet personnel Studio Ordinaire est distinct.

| User story de travail | Critères d’acceptation convenus |
| --- | --- |
| Un membre publie une annonce. | Membre connecté, titre et description renseignés, type `DON` ou `TROC`. Une annonce valide apparaît dans la liste. Une annonce incomplète est refusée. |
| Un membre consulte les annonces disponibles. | La liste présente les annonces actives et distingue les dons des trocs. Une annonce retirée disparaît de la liste. |
| Un modérateur retire une annonce. | Le rôle `MODERATEUR` peut la retirer. L’API refuse cette opération à un membre ordinaire. |

### Grille d’évaluation à conserver comme checklist

| Critère | Preuve attendue au niveau visé |
| --- | --- |
| 1 — Protocole d’expérimentation | Environnement et versions, étapes reproductibles, interactions entre technologies, difficultés, limites et résultats qui justifient la décision. Tester seulement un langage, une communication REST front/back ou des tests unitaires locaux ne suffit pas. |
| 2 — Qualité du prototype | Le POC valide les points clés de l’architecture présentée. Une documentation permet de le lancer et de l’utiliser. |
| 3 — Fonctionnalité métier | La démonstration répond au besoin métier et aux critères d’acceptation du backlog. |
| 4 — CI/CD | Schéma CI/CD détaillé et pipeline réellement intégré au POC selon le processus décrit. Documenter également les contrôles de sécurité du cycle de vie. |
| 5 — Déploiement | Le POC tourne dans un environnement géré par un orchestrateur ou un fournisseur cloud. Montrer disponibilité et montée en charge. |
| 6 — Indicateurs | Au moins quatre indicateurs mesurés. Interpréter les écarts et en tirer des améliorations liées à la dette technique. |
| 7 — Tests | Formaliser types de tests, outils, résultats attendus et parties prenantes. Exécuter avec succès au moins deux types dans le pipeline. |
| 8 — Sécurité et remédiation | Prioriser et justifier les actions sur les risques critiques concernés. La grille attend au moins deux bonnes pratiques intégrées au POC. Les consignes écrites demandent HTTPS, authentification, autorisation et scan de vulnérabilités. |
| 9 — Compétences | Recenser les compétences de l’équipe fictive, les expertises à acquérir et détailler au moins une formation, avec un objectif et une mise en pratique. |
| 10 — Soutenance | Schémas lisibles, vocabulaire technique précis, démo répétée. Lancer le test de charge à l’oral. Une vidéo de secours a été évoquée. |

## 2. Décisions d’architecture et justifications

| Statut | Décision ou direction de travail | Justification dans les échanges |
| --- | --- | --- |
| Acté | Architecture microservices dans un monorepo. Chaque service métier vit dans un sous-dossier de `api/`, avec son code, ses tests et son build. | Ajouter les services progressivement, avec un découpage par domaine. |
| Retenu pour la V1 | Un premier service métier, `annonces-service`. Publication, consultation et modération restent ensemble. | Ces opérations relèvent du même domaine. La V1 doit rester suffisamment petite pour permettre la démonstration complète. |
| Base de travail | React pour le navigateur, Java/Spring Boot pour l’API, PostgreSQL pour les annonces. | Le schéma distingue l’interface, l’application métier et la persistance. Spring Boot est déjà utilisé dans le bac à sable. Le front et la persistance sont encore à mettre en œuvre. |
| Acté | Keycloak pour l’identité et les rôles. Spring Boot valide le jeton d’accès et applique les permissions métier. | Vérifier explicitement les différences entre un visiteur, un membre et un modérateur. L’autorisation ne dépend pas seulement de l’interface ni d’une éventuelle gateway. |
| Direction retenue | Docker Compose à la racine pour le développement local. Un Dockerfile à côté du code de chaque composant construit. | Centraliser le lancement de la pile locale et laisser chaque composant construire sa propre image. Aucun dossier `docker/` séparé n’a été retenu pour la V1. |
| Direction retenue | Kubernetes pour la démonstration, avec Ingress HTTPS vers le front et l’API. Déploiement manuel documenté de l’image publiée. | Satisfaire le critère d’exécution réelle dans un environnement orchestré et permettre d’observer le POC sous charge. Le PDF ne pénalise pas l’impossibilité d’automatiser le déploiement en préproduction ou production dans le pipeline. |
| Base de travail | Prometheus pour la collecte des métriques de l’API. | Montrer l’observabilité et appuyer les mesures de temps de réponse et d’erreurs. |
| Ouvert, prévu dans l’architecture cible | API Gateway ajoutée si un deuxième service métier ou un besoin de routage commun le justifie. `api/gateway/` est l’emplacement discuté. Spring Cloud Gateway a été citée comme option. | L’Ingress peut router directement vers le premier service dans la V1. Si la gateway est ajoutée, elle se place derrière l’Ingress. La limitation de requêtes a été citée comme exemple de politique commune. |

**Flux convenu.** Le navigateur accède au front par HTTPS et passe par Keycloak pour la connexion OpenID Connect. L’Ingress achemine les requêtes vers le front et le service annonces. L’API vérifie les jetons avec les clés de Keycloak et lit ou écrit les annonces dans PostgreSQL. Prometheus collecte des métriques de l’API. SonarQube intervient dans la chaîne de livraison, tandis que Keycloak intervient à l’exécution.

**Deux schémas distincts à maintenir.** Le schéma d’architecture montre composants, communications, hébergement, terminaison HTTPS et contrôle des permissions. Le schéma CI/CD détaille les déclencheurs, les contrôles, la publication et le déploiement. Les schémas Mermaid rapportés dans le transfert sont désormais conservés ci-dessous. Ils décrivent la cible, pas une infrastructure opérationnelle.

```mermaid
flowchart TD
    U["Navigateur"] -->|"HTTPS"| I["Ingress Kubernetes"]
    I -->|"Interface web"| F["React"]
    I -->|"/api/annonces"| A["API Spring Boot"]
    I -->|"Connexion OpenID Connect"| K["Keycloak"]
    A -->|"Clés de vérification des jetons"| K
    A -->|"Lecture et écriture des annonces"| D["PostgreSQL"]
    P["Prometheus"] -->|"Collecte des métriques"| A
```

## 3. Arborescence cible du monorepo

Cette arborescence décrit la cible discutée. Elle ne représente pas encore le contenu du dossier de travail.

```text
petite-maison-epouvante/
├── compose.yaml
├── .env.example
├── .gitignore
├── .gitlab-ci.yml
├── README.md
├── api/
│   └── annonces-service/
│       ├── Dockerfile
│       ├── pom.xml
│       └── src/
│           ├── main/
│           │   ├── java/fr/petitemaison/annonces/
│           │   │   ├── web/
│           │   │   ├── application/
│           │   │   ├── domain/
│           │   │   ├── persistence/
│           │   │   └── security/
│           │   └── resources/
│           └── test/
├── frontend/
│   ├── Dockerfile
│   └── src/
├── infra/
│   ├── keycloak/
│   └── kubernetes/
└── docs/
    ├── architecture/
    └── experimentation/
```

Convention cible à mettre en place : `.env` local ignoré par Git, `.env.example` versionné sans vrais secrets. Ces deux fichiers et `.gitignore` sont encore absents. Les secrets CI et de déploiement se configurent séparément. Compose doit orchestrer le front, l’API et PostgreSQL en local. Pour Keycloak en développement, les échanges laissent le choix entre Compose et un lancement autonome sous PowerShell. Le fichier CI à la racine correspond à la direction GitLab discutée. Aucun hébergement Git ni runner n’a été confirmé.

Les couches du service ont les responsabilités suivantes. `web/` porte les routes, `application/` les cas d’utilisation, `domain/` les modèles et règles, `persistence/` l’accès à PostgreSQL et `security/` la validation des jetons et les autorisations. Un nouveau besoin dans le domaine annonces enrichit ce service. Un service indépendant, par exemple un éventuel service de notifications, aurait son propre dossier sous `api/`. Cette logique ne crée aucun service supplémentaire pour la V1.

## 4. Technologies, offres évoquées et versions

Les offres ci-dessous sont celles rapportées par le transfert, sans vérification commerciale actuelle ; leur disponibilité et leurs conditions devront être vérifiées au moment du choix. Les seules versions fixées dans un fichier sont celles du bac à sable. La colonne « offre gratuite » identifie la distribution ou le niveau disponible des outils déjà évoqués. Elle ne fige aucun nouvel outil ni numéro de version.

| Technologie | Statut | Offre gratuite ou distribution | Version fixée dans le projet |
| --- | --- | --- | --- |
| Java / Spring Boot / Spring Security | Bac à sable écrit | OpenJDK et frameworks open source. Distribution JDK non choisie. | Cible Java **17** et parent Spring Boot **3.5.8** dans le POM. Spring Security est géré par le parent Maven. |
| Maven | Build du bac à sable | Apache Maven, libre. | Non fixée. Aucun wrapper dans les fichiers actuels. |
| Keycloak | Demandé explicitement | Distribution open source. | Non fixée. |
| SonarQube | Demandé explicitement | SonarQube Community Build est l’offre gratuite auto-hébergée. L’instance et le mode d’intégration restent à confirmer. | Non fixée pour le serveur ou le scanner. |
| GitLab CI/CD | Direction du pipeline | GitLab Free est le niveau gratuit. L’hébergement et la capacité du runner restent à confirmer. | Non fixée. |
| React, PostgreSQL, Kubernetes, Prometheus | Base d’architecture | Projets open source. Un hébergement ou un cluster managé peut avoir des coûts indépendants de la licence. | Aucune version fixée. |
| Docker / Docker Compose | Direction pour le local | Compose est open source. Sur Windows, les conditions de gratuité de Docker Desktop dépendent de l’usage, notamment l’usage éducatif. | Non fixées. Runtime local non confirmé. |
| JUnit, Spring Boot Test, Spring Security Test, Mockito, MockMvc | Présents ou utilisés dans le squelette | Outils et bibliothèques open source. | Versions transitives ou gérées par le parent Spring Boot. |
| Trivy | Exemple discuté pour le scan | Scanner open source. | Outil et version à confirmer. |
| Siege ou Apache JMeter | Exemples pour le test de charge | Outils open source. | Outil et version à confirmer. |
| Spring Cloud Gateway | Option discutée | Projet open source. | Aucun choix d’implémentation ni de version. |

Références éditeurs pour les offres et le comportement à vérifier au moment de configurer les outils. [SonarQube Community Build](https://www.sonarsource.com/open-source-editions/sonarqube-community-edition/) · [GitLab Free](https://about.gitlab.com/pricing/) · [Docker Desktop](https://docs.docker.com/subscription/desktop-license/) · [Spring Security dans Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/reference/web/spring-security.html)

## 5. CI/CD, tests et qualité

**Flux convenu.** Push ou merge request → tests unitaires et d’intégration → rapport de couverture → analyse SonarQube et résultat du Quality Gate → construction et scan de l’image → publication au registre si les contrôles passent → déploiement manuel documenté sur Kubernetes. L’analyse SonarQube et le scan d’image répondent à deux besoins distincts. Le Quality Gate doit avoir un effet sur la publication, et l’expérimentation doit démontrer son comportement. Le schéma push/merge request exprime le flux prévu. L’application exacte de l’analyse selon la branche et les capacités de l’édition gratuite reste à régler.

```mermaid
flowchart TD
    G["Push ou merge request"] --> T["Tests unitaires et d’intégration"]
    T --> S["Rapport de couverture et analyse SonarQube"]
    S --> Q{"Quality Gate validé ?"}
    Q -->|"Non"| E["Pipeline en échec"]
    Q -->|"Oui"| B["Construction et scan de l’image"]
    B -->|"Scan conforme"| R["Publication au registre"]
    B -->|"Scan non conforme"| E
    R --> D["Déploiement manuel documenté sur Kubernetes"]
```

**Stratégie de test prévue.** Automatiser les tests unitaires des règles d’annonces et les tests d’intégration API/base/permissions. Vérifier les critères d’acceptation sur le parcours métier. Exécuter un test réel avec Keycloak pour distinguer l’intégration réelle du test avec décodeur simulé. Formaliser les outils, responsabilités, résultats attendus et rapports. Les tests de charge sont à lancer à l’oral. Leur intégration à la CI est facultative. Le scénario de disponibilité discuté consiste à observer le taux d’erreur lors du redémarrage contrôlé d’une instance dans l’environnement de démonstration.

| Dimension | Indicateur de travail | Donnée attendue |
| --- | --- | --- |
| Fonctionnalité | Pourcentage de critères d’acceptation validés | Résultats des scénarios métier. |
| Performance | p95 du temps de réponse de la liste à une charge définie | Rapport de charge et conditions de mesure. |
| Maintenabilité | Nombre de nouveaux problèmes de maintenabilité | Rapport SonarQube. |
| Fiabilité | Taux de requêtes en erreur pendant le redémarrage contrôlé | Mesure pendant le scénario de disponibilité. |

Les seuils, le profil de charge et les chiffres réels restent à établir. La couverture est un signal complémentaire de la CI déjà évoqué. Elle ne se substitue pas aux quatre mesures de travail. Les résultats servent à justifier les améliorations de qualité et le plan de remédiation, en s’appuyant si utile sur l’ISO 25010.

## 6. État réel des fichiers et configuration existante

**Réalisé et inspecté dans cette session.** Les cinq fichiers du tableau ci-dessous ont été lus intégralement. Les chemins `work/lpe-sandbox/` et `outputs/lpe-sandbox.zip` cités dans le transfert appartenaient à l’environnement d’origine ; l’archive n’est pas présente ici.

Arborescence actuelle après centralisation documentaire :

```text
lpe-sandbox/
├── AGENTS.md
├── README.md
├── pom.xml
├── docs/
│   ├── PROJECT_CONTEXT.md
│   └── README.proposed.md
├── src/
│   ├── main/java/fr/petitemaison/SandboxApplication.java
│   ├── main/resources/application.properties
│   └── test/java/fr/petitemaison/ModerationDemoTest.java
└── target/
    ├── classes/application.properties
    ├── classes/fr/petitemaison/SandboxApplication.class
    ├── classes/fr/petitemaison/ModerationDemo.class
    └── test-classes/fr/petitemaison/ModerationDemoTest.class
```

Les binaires présents ne constituent pas une preuve de réussite des tests. La configuration générée dans `target/` ne remplace pas celle de `src/main/resources/`.
| Fichier dans le bac à sable | Contenu |
| --- | --- |
| `pom.xml` | Maven, identifiants `fr.petitemaison:bac-a-sable:0.1.0-SNAPSHOT`, cible Java 17, Spring Boot 3.5.8, starters Web et OAuth2 Resource Server et dépendances de test. |
| `src/main/java/fr/petitemaison/SandboxApplication.java` | Application et contrôleur de démo. API sans session, validation JWT, conversion de `lpe_roles` en autorités `ROLE_*`, route de modération réservée à `MODERATEUR`, autres routes refusées. |
| `src/main/resources/application.properties` | Écoute locale sur `127.0.0.1:8081`. Émetteur fourni par `LPE_ISSUER_URI`, valeur par défaut `http://localhost:8080/realms/lpe`. Audience attendue `lpe-api`. |
| `src/test/java/fr/petitemaison/ModerationDemoTest.java` | Trois tests Spring Boot/MockMvc. Le `JwtDecoder` est simulé afin d’exercer le contrôle des rôles et les réponses HTTP sans instance Keycloak. Ce test ne couvre pas les vérifications cryptographiques du décodeur réel. |
| `README.md` | Prérequis, `mvn test`, `mvn spring-boot:run`, configuration Keycloak manuelle, scénario d’essai et preuves à conserver. |

**Contrat de configuration écrit dans le README.** Realm `lpe`. Deux comptes distincts et rôles `MEMBRE` et `MODERATEUR`. Client de test OpenID Connect avec Authorization Code et PKCE S256, URI de redirection exacte, mapper de rôles vers la claim multivaluée `lpe_roles` et mapper pour l’audience `lpe-api`, dans le jeton d’accès. Aucun export de realm ni configuration réellement importée n’a été fourni. Aucun jeton ni secret ne doit être reproduit dans les preuves.

| Essai prévu sur `GET /api/demo/moderation` | Résultat attendu, non observé |
| --- | --- |
| Sans jeton | `401` |
| Jeton d’accès avec `MEMBRE` | `403` |
| Jeton d’accès avec `MODERATEUR` | `204` |

**État de vérification.** Le transfert indiquait que Maven n’était pas disponible lors de la création initiale ; sa disponibilité actuelle n’a pas été vérifiée. Le dossier contient désormais des fichiers compilés mais aucun rapport de compilation ou de test. La réussite des tests automatisés, les essais avec Keycloak réel et les mesures de charge ne sont pas établis. La route vérifie uniquement le droit de modérer ; elle ne retire aucune annonce. Le front, le service métier, PostgreSQL, Compose, les Dockerfiles, l’export Keycloak, le pipeline SonarQube et les manifestes Kubernetes sont absents.
## 7. Décisions ouvertes à conserver comme telles

- Dépôt GitLab et registre concrets, type de runner et modalités d’accès à SonarQube. Instance, version, scanner, seuils et conditions du Quality Gate à déterminer. Ne pas présumer que l’édition gratuite couvre tous les cas de branche ou de merge request.
- Exécution locale de Keycloak dans Compose ou séparément dans PowerShell. Versions exactes, nom du client et URI de redirection à fixer au moment de configurer l’environnement. Un souhait antérieur de lancer Keycloak sans Docker sous PowerShell est connu, sans installation validée ici.
- Cluster Kubernetes concret, mode d’hébergement, région, paramètres d’Ingress, DNS/TLS et configuration du scénario de disponibilité. Aucun hébergement européen n’est provisionné.
- Contrat détaillé de l’API métier, schéma PostgreSQL, versions des outils encore non fixées, variables d’environnement et noms d’images.
- Outil de scan d’image, outil de charge, profil de charge, cibles des quatre mesures, responsables de tests et détails de l’action de formation.
- Déclencheur et implémentation d’une éventuelle gateway. Aucun deuxième service métier ni aucune gateway n’a été engagé dans la V1.

## 8. Feuille de route de reprise

1. **Code retrouvé ; migration à faire.** Ouvrir la racine effective indiquée plus haut. La migration vers `api/annonces-service/` devra être présentée avant application. Conserver les paramètres et le contrat du bac à sable pendant son expérimentation.
2. **Centralisation réalisée ; README en attente.** Le backlog et les deux schémas cibles sont conservés dans ce document. Faire valider la proposition du README avant application.
3. **Valider l’expérimentation Keycloak/Spring Boot.** Vérifier les prérequis, exécuter `mvn test`, démarrer le service et vérifier les trois cas avec un Keycloak réellement configuré. Consigner versions, étapes, résultats attendus et constatés, difficultés et limites.
4. **Valider le premier pipeline SonarQube.** Exécuter les tests, remonter la couverture et prouver le comportement du Quality Gate. Documenter cette seconde partie de l’expérimentation. Garder les sorties réelles pour le jury.
5. **Construire le parcours métier V1.** Ajouter persistance PostgreSQL, interface React, publication, consultation et retrait. Démontrer les critères d’acceptation et compléter les tests unitaires et d’intégration. Rendre le démarrage local reproductible avec Compose et le modèle d’environnement.
6. **Compléter la livraison et le déploiement.** Construire, scanner et publier les images après les contrôles. Déployer le vrai POC sur Kubernetes selon la procédure manuelle documentée. Vérifier HTTPS, les rôles et la collecte de métriques.
7. **Mesurer, auditer et préparer l’oral.** Mesurer les quatre indicateurs, démontrer la disponibilité et la montée en charge, analyser les résultats et prioriser les corrections. Finaliser la cartographie des compétences et la formation. Répéter la démo, y compris le lancement du test de charge pendant la soutenance.

## Sources de référence

- [Consignes de l’évaluation de bloc](https://chatgpt.com/library?file_id=libfile_2ea0543dc8808191acdc9b41d2560f8f&account_id=personal)
- [Contexte La Petite Maison de l’Épouvante](https://chatgpt.com/library?file_id=libfile_a87527259f1081919fd8ccc22a49391a&account_id=personal)
- Les cinq photos de la grille partagées dans la conversation, synthétisées au § 1.
- Les échanges sur le backlog, l’architecture, le bac à sable, le monorepo, Docker Compose et la gateway, et les fichiers du bac à sable inspectés dans l’espace de travail.
