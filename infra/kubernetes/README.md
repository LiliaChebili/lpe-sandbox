# Déploiement Kubernetes — préparation, non exécutée

`workloads.yaml.example` décrit l’API (2 réplicas), le front (2 réplicas), leurs Services et l’Ingress HTTPS. Ce fichier est un modèle, pas la preuve d’un déploiement. Aucun cluster ni domaine n’a été choisi ou provisionné.

Prérequis à fournir : cluster, contrôleur Ingress nginx, DNS, certificat TLS, registre accessible, PostgreSQL persistant et Keycloak en mode production avec HTTPS. Le Keycloak `start-dev` de Compose reste strictement local. Le dimensionnement et la haute disponibilité des dépendances restent à définir.

1. Publier les images après le Quality Gate et le scan. Construire le frontend avec `VITE_KEYCLOAK_URL` égal à l’URL publique HTTPS de Keycloak (variable CI `FRONTEND_KEYCLOAK_URL`).
2. Créer le namespace `lpe`, le secret `lpe-database` contenant `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, le secret TLS `lpe-tls` et, si nécessaire, les accès au registre privé. Utiliser votre gestionnaire de secrets ; ne pas versionner leurs valeurs.
3. Configurer le realm et le client public `lpe-web` : URL de redirection exacte `https://votre-domaine/`, origine exacte, URL de déconnexion et PKCE S256. Créer de vrais comptes sans importer les utilisateurs locaux de démonstration.
4. Copier le modèle dans un fichier de travail, remplacer les images par leurs tags de commit, les domaines, l’émetteur, l’URL JWKS et `KEYCLOAK_ORIGIN`. Ajouter `imagePullSecrets` si le registre l’exige.
5. Valider côté serveur avant application : `kubectl -n lpe apply --dry-run=server -f <fichier-adapte>`, puis appliquer et attendre `kubectl -n lpe rollout status deployment/annonces-service` et `deployment/frontend`.
6. Vérifier la connexion, la publication, la consultation, les refus d’accès et le retrait sur le domaine HTTPS. Vérifier que le port de métriques 8082 n’est pas exposé par l’Ingress.

Prometheus doit être configuré pour découvrir les pods et leur port 8082 ; les annotations ne suffisent pas sans configuration de collecte. Le modèle ne provisionne pas Prometheus, PostgreSQL, Keycloak, le DNS ou les certificats. Ajouter les politiques réseau et la supervision adaptées au cluster retenu.

Pour la démonstration de disponibilité, mesurer les erreurs pendant un `rollout restart` contrôlé de l’API, après validation du scénario. Deux réplicas seuls ne démontrent ni haute disponibilité de toute la chaîne, ni montée en charge. Ces mesures restent à effectuer.

## Profils utilisateurs

Le modèle inclut aussi `utilisateurs-service` (2 réplicas, ports 8083/8084) et la route `/api/utilisateurs`. Fournir une base PostgreSQL distincte et un secret `lpe-users-database` contenant `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`. Adapter également son image et vérifier son rollout. La base du service annonces ne doit pas être partagée avec les profils. Aucun déploiement de ce modèle n’est attesté.
