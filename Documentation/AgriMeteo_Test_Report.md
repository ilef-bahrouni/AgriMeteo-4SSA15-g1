# AgriMeteo : rapport de tests

Date : 30 décembre 2026.

## Résultats

| Test | Résultat |
|---|---|
| Compilation des 9 projets Maven | Réussie |
| Tests automatiques Maven | 19 sur 19 |
| Test de bout en bout par la Gateway (`tests/e2e_test.py`) | 121 vérifications sur 121 |
| Parcours dans un navigateur (Chromium) | Réussi |
| Construction des 9 images Java avec leur Dockerfile | Réussie, avec une image de base équivalente |
| Syntaxe de `docker-compose.yml` | Valide |

## Environnement

| Composant | Utilisé pendant le test |
|---|---|
| Keycloak 26.1.0, RabbitMQ 3.12, PostgreSQL 16, MySQL 8.0 | Réels, sans conteneur |
| MongoDB | **Remplacé** par `mongo-java-server`, un serveur de test en mémoire |
| Météo | Données marquées `SIMULATION` : Open-Meteo n'était pas joignable |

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

- **Le démarrage complet avec `docker compose up`.** À faire avant la soutenance.
- MongoDB réel et données réelles d'Open-Meteo.
- L'image Docker du frontend.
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
