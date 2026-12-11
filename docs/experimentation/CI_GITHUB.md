# CI GitHub Actions — 10 décembre 2026

## Complément du 11 décembre : PR et branches de fonctionnalités

Le pipeline vérifie les PR vers dev/main aux événements opened, synchronize, reopened, edited et ready_for_review. Le push dev est retiré pour éviter un run supplémentaire ; le push main conserve les contrôles et la livraison. Les modifications de titre/description déclenchent également edited. SonarCloud et GHCR restent sur main hors PR. Le flux feature → dev → main et une branche par fonctionnalité cohérente sont enregistrés dans AGENTS.md.

Validation locale : actionlint sans erreur ; contrôle des cibles, événements PR, absence de pull_request_target et maintien du push main réussi ; sept workflows et 12 blocs Bash vérifiés ; diff --check sans erreur. Aucun test métier relancé pour ce changement de déclenchement uniquement, aucune exécution distante ni protection de branche configurée.

## Complément du 11 décembre : SonarCloud

Après confirmation des prérequis manuels par l’utilisateur, `quality.yml` transmet `SONAR_ORGANIZATION` à Maven et échoue explicitement si la variable manque. Les clés fournies (`LiliaChebili_lpe-sandbox`, `liliachebili`) sont documentées ; le token reste exclusivement un secret GitHub. L’exemple de workflow autonome n’est pas ajouté, afin de conserver l’orchestration existante et Java 17.

Validation relancée : actionlint 1.7.12 sans erreur ; sept YAML, ordre des appels et liens vérifiés ; 12 blocs shell valides avec bash -n ; git diff --check sans erreur. Le contrôle Node a nécessité une relance hors du bac à sable après un EPERM Windows. Aucun changement métier, aucune nouvelle exécution des tests métier, aucune analyse SonarCloud distante, aucun commit ni push pendant cette intervention.

Demande : un fichier YAML par service et un pipeline qui les enchaîne. Correction explicite de l’utilisateur : dépôt GitHub, branches main et dev, abandon de GitLab pour la CI active.

## Vérifications réalisées

- Remote local confirmé : `https://github.com/LiliaChebili/lpe-sandbox.git`.
- Branche locale constatée : `dev`. Aucune bascule de branche, aucun commit ni push effectué.
- Les sept workflows ont passé `actionlint 1.7.12` sans erreur (code de sortie 0). ShellCheck et Pyflakes ne sont pas installés et ont été désactivés pour cette validation ; elle couvre la syntaxe Actions, les expressions et les contrats de workflows réutilisables.
- Contrôle local complémentaire : parsing des sept YAML, ordre de la chaîne `needs`, présence des workflows appelés, contrats d’entrées, restrictions main/publication et liens documentaires valides. Les 12 blocs de commandes passent `bash -n`. `git diff --check` ne signale aucune erreur de whitespace.
- Commande frontend utilisée par le workflow : `npm test -- --reporter=default --reporter=junit --outputFile.junit=reports/junit.xml`. Les 16 tests ont réussi et le fichier JUnit a été généré.
- La première tentative des tests sous le bac à sable Windows a échoué sur un accès Node `EPERM` avant exécution ; la relance autorisée hors du bac à sable a réussi.

Les sources métier et tests Java ne sont pas modifiés. Leurs 33 succès précédents sur PostgreSQL sont documentés dans [UTILISATEURS.md](UTILISATEURS.md) ; ils ne sont pas présentés comme une nouvelle exécution GitHub.

## À vérifier à distance

Pousser les workflows, configurer SonarQube et lancer les runs main/dev/PR. Vérifier les rapports, l’arrêt sur échec, les seuils du Quality Gate, les résultats Trivy et les droits GHCR. Un scan HIGH/CRITICAL peut bloquer les images existantes : les résultats doivent guider la remédiation, sans affaiblir le seuil.

Aucune exécution distante ni publication n’est attestée dans cette modification. Les anciens fichiers GitLab de la tentative interrompue sont retirés ; le fichier initial est archivé sans perdre son contenu.
