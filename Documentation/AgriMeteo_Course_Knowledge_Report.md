# AgriMeteo : ce que le cours demande et où il est appliqué

## Lecture des supports

- **Lus en entier :** présentation du mini-projet, fiche module, ateliers Eureka, Actuator, API Gateway, OpenFeign, RabbitMQ et Keycloak, cours RabbitMQ et Keycloak.
- **Lus en grande partie :** chapitres 5 et 6, atelier 8 (Docker) sur Blackboard, pages 1 à 4 sur 15.
- **Parcourus seulement :** chapitres 1 à 4 et atelier 1.
- **Non lus :** code des projets d'exemple (`.zip`, `.rar`).
- **Non disponibles :** cours Docker Compose et atelier 9, verrouillés sur Blackboard le 30 décembre 2026.

## Application dans le projet

| Sujet | Ce que le cours enseigne | Dans AgriMeteo |
|---|---|---|
| Découpage | Un service par domaine, une base par service | 7 services, 7 bases, un compte par base |
| REST | Noms au pluriel, codes HTTP, Problem Details | Tous les services |
| Eureka | Port 8761, `@EnableDiscoveryClient` | `eureka-server` et 8 clients |
| Actuator | `health`, `info`, `metrics`, santé transmise à Eureka | `eureka.client.healthcheck.enabled=true` |
| Gateway | Routes statiques et dynamiques, Random, Swagger unifié | `api-gateway/application.properties` |
| Circuit breaker | Bonus de l'atelier 6 | Un circuit par service, réponse 503 claire |
| OpenFeign | Appel par nom Eureka, erreurs 404, 502, 503, timeouts | Packages `client` et `GlobalExceptionHandler` |
| RabbitMQ | Le consommateur déclare la queue, publication vers un exchange, idempotence | Packages `messaging` |
| Keycloak | Rôles `admin` et `user` dans `resource_access.apiGateway` | Realm importé automatiquement |
| Sécurité | Front, puis Gateway, puis microservice ; 401 et 403 | Trois contrôles successifs |
| Docker | `FROM eclipse-temurin`, `EXPOSE`, `ADD`, `ENTRYPOINT` | Un `Dockerfile` par service |
| Docker Compose | Livrable demandé | `docker-compose.yml` |

## Écarts avec les supports

| Support | Projet | Raison |
|---|---|---|
| Java 17 dans l'atelier Docker | Java 21 | Version déjà choisie pour Field et Weather |
| `spring.cloud.gateway.routes` | `spring.cloud.gateway.server.webflux.routes` | Nouveau nom de la propriété |
| Message RabbitMQ en texte | JSON avec enveloppe | Plusieurs champs à transmettre |
| `CircuitBreaker=name=...` sur une ligne | Propriétés `args` séparées | La forme courte renvoyait 500 au lieu de 503 |
| Quatre services individuels et un commun | Cinq individuels et deux communs | Équipe de cinq |
