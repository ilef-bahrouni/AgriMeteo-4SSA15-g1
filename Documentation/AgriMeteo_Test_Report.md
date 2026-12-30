# AgriMeteo : rapport de tests

Date : 30 décembre 2026.

## Résultats

| Test | Résultat |
|---|---|
| Compilation des 9 projets Maven | Réussie |
| Tests automatiques Maven | 19 sur 19 |
| Test de bout en bout par la Gateway (`tests/e2e_test.py`) | 121 vérifications sur 121 |
| Parcours dans un navigateur (Chromium) | Réussi |
| Construction des 10 images Docker | Réussie (Docker Desktop, Windows) |
| Démarrage complet avec `docker compose up` | 15 conteneurs démarrés |

## Environnement

Le test de bout en bout a été exécuté deux fois avec le même résultat :

| Composant | Avec Docker Compose (Windows) | Sans conteneur (Linux) |
|---|---|---|
| Keycloak 26.1.0, RabbitMQ, PostgreSQL 16, MySQL 8.0 | Réels | Réels |
| MongoDB | Réel (`mongo:7`) | Remplacé par `mongo-java-server` |
| Météo | Données réelles d'Open-Meteo | Données marquées `SIMULATION` |

Le parcours dans le navigateur et les pannes ci-dessous ont été testés sans conteneur.

## Ce que couvre le test de bout en bout

- **Sécurité :** 401 sans token, 403 selon le rôle ou le propriétaire.
- **CRUD :** 13 ressources créées, lues, modifiées et supprimées en base.
- **Événements :** chaîne complète jusqu'à la notification, sol sec, capteur en panne.
- **OpenFeign :** parcelle inexistante (404), parcelle d'autrui (403), conseil immédiat.
- **Documentation :** contrat OpenAPI de chaque service par la Gateway.

## Pannes provoquées

| Panne | Résultat observé |
|---|---|
| Message invalide | Placé dans la dead-letter queue après les essais |
| Notification arrêtée | Message en attente, puis traité après le redémarrage |
| Field arrêté | 503 clair sur la Gateway et sur l'appel OpenFeign |
| Field redémarré | De nouveau joignable après environ 13 secondes |
| Événement livré deux fois | Un seul effet (tests automatiques) |
| Compte `irrigation` sur la base `sensor_db` | Connexion refusée |

## Non vérifié

- Le parcours complet dans le navigateur avec la version Docker : seul le chargement de la page et la redirection vers Keycloak ont été observés.
- Le load balancing avec deux instances et l'algorithme Random.
- La montée en charge.

## Relancer le test

Services démarrés, avec les valeurs de `.env` (Windows, Python 3) :

```bat
set GATEWAY_CLIENT_SECRET=...
set DEMO_ADMIN_PASSWORD=...
set DEMO_USER_PASSWORD=...
python tests\e2e_test.py
```
