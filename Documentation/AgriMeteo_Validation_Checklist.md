# AgriMeteo : liste de validation

Légende : **OK** = vérifié par un test ; **À vérifier** = réalisé, mais pas encore testé dans les conditions finales.

| Exigence | État | Comment le montrer |
|---|---|---|
| Un microservice par étudiant | OK | Table des responsables du README |
| Une base par service | OK | `AgriMeteo_Database_Design.md` |
| CRUD avec validation et erreurs | OK | Application ou Swagger |
| Eureka | OK | http://localhost:8761 : 8 applications `UP` |
| Gateway et Swagger unifié | OK | http://localhost:8095/swagger-ui.html |
| Keycloak et rôles | OK | Se connecter avec amine, puis ahmed |
| Communication synchrone | OK | Créer un capteur sur une parcelle inexistante : 404 |
| Communication asynchrone | OK | Créer une parcelle, puis ouvrir Notifications |
| Dead-letter queue et doublons | OK | Console RabbitMQ, tests automatiques |
| Frontend relié à la Gateway | OK | Ajouter, modifier, supprimer une parcelle |
| Diagrammes UML | OK | `Documentation/Diagrams/images` |
| Dockerfiles | OK | `docker compose build` |
| Démarrage par `docker compose` | OK | `docker compose ps` : 15 conteneurs |
| Load balancing Random | À vérifier | `LB_ALGORITHM: random` et deux instances |
| Outil de gestion de projet | À faire par l'équipe | GitHub Projects ou Trello |
| Commits de chaque membre | À faire par l'équipe | Historique Git |

## Scénario de démonstration

1. Se connecter avec **amine**. Montrer que la connexion se fait sur Keycloak.
2. Créer une parcelle de tomates.
3. Ouvrir **Relevés météo**, **Risques ravageurs**, **Recommandations** et **Notifications** : tout est arrivé par RabbitMQ.
4. Ajouter un capteur d'humidité du sol, puis demander un **Conseil d'irrigation** : appel OpenFeign.
5. Passer le capteur **en panne** : une notification arrive.
6. Arrêter Notification (`docker compose stop notification-service`), créer une parcelle, montrer le message en attente dans RabbitMQ, puis redémarrer le service.
7. Se connecter avec **ahmed** : le menu **Utilisateurs** apparaît.
