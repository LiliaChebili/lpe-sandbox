# Utilisateurs — profils privés

Service Spring Boot indépendant : port applicatif 8083, supervision 8084, base PostgreSQL `utilisateurs`. Keycloak conserve la responsabilité des identifiants de connexion, mots de passe et rôles.

| Route | Accès | Comportement |
| --- | --- | --- |
| GET `/api/utilisateurs/me` | MEMBRE ou MODERATEUR | Lit son profil ; retourne des textes vides sans écriture si aucun profil n’est enregistré |
| PUT `/api/utilisateurs/me` | MEMBRE ou MODERATEUR | Crée ou remplace son propre profil |

Corps PUT : `nomAffiche` obligatoire (80 caractères maximum), `biographie` optionnelle (1000), `ville` optionnelle (100). Les propriétés inconnues sont refusées. Le sujet JWT est la seule source d’identité ; il n’existe pas d’endpoint prenant un identifiant utilisateur arbitraire. Réponses : 200, 400 (saisie), 401 (jeton absent/invalide), 403 (droits insuffisants), 409 (modification concurrente).

Depuis la racine du monorepo :

```bash
node scripts/init-local.mjs
docker compose up --build -d utilisateurs-service frontend
mvn -pl api/utilisateurs-service -am verify
```

Tests : règles et limites du profil, persistance, remplacement sans doublon, isolation entre utilisateurs, refus d’usurpation de rôle/identité, autorisations, signature/émetteur/audience/expiration JWT. Les tests locaux utilisent H2 ; les variables `TEST_USERS_DATABASE_URL`, `TEST_USERS_DATABASE_USER`, `TEST_USERS_DATABASE_PASSWORD` permettent une base PostgreSQL **de test dédiée**. Les tests nettoient la table profils : ne jamais les exécuter contre la base utilisateur.

La consultation navigateur se fait depuis **Mon profil** sur http://localhost:3000 après connexion. Aucune modification du realm Keycloak existant n’est nécessaire.
