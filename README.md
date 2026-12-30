# AgriMeteo

Plateforme de météo et d'irrigation agricole en architecture microservices. L'agriculteur crée une parcelle ; AgriMeteo relève la météo, évalue le risque de ravageurs, calcule un conseil d'irrigation et envoie une notification.

Mini-projet Architecture Web Distribuée, ESPRIT 2026-2027, classe 4SSA15, groupe 1.

## Équipe

| Membre | Microservice | Base |
|---|---|---|
| Mohamed | Field Management | MongoDB |
| Rayen | Weather | H2 |
| Yassine | Sensor & Telemetry | PostgreSQL |
| Ilef | Irrigation | PostgreSQL |
| Ala | Notification | PostgreSQL |
| Commun | Pest Management | MySQL |
| Commun | User | MySQL |
| Commun | API Gateway, Eureka, Keycloak, RabbitMQ, frontend | |

## Architecture

![Architecture logique](Documentation/Diagrams/images/AgriMeteo_Logical_Architecture.png)

**Technologies :** Java 21, Spring Boot 4.1.3, Spring Cloud 2025.1.5, OpenFeign, RabbitMQ, Keycloak, Angular 21, Docker Compose.

## Structure

```
Backend/          7 microservices, eureka-server, api-gateway
Frontend/         application Angular
Documentation/    documents, Presentation/, Diagrams/
docker/           realm Keycloak et création des bases
tests/            test de bout en bout
docker-compose.yml
```

## Lancer le projet

Il faut Docker Desktop et un JDK 21.

```bat
copy .env.example .env
notepad .env
build-all.cmd
docker compose up -d --build
```

Remplacez chaque `changeme` dans `.env`, puis ouvrez http://localhost:4200. Comptes de démonstration : `ahmed` (admin) et `amine` (agriculteur), avec les mots de passe choisis dans `.env`.

Détails et dépannage : [guide de démarrage](Documentation/AgriMeteo_Deployment_Guide.md).

## Documentation

- [Architecture](Documentation/AgriMeteo_Architecture_Specification.md)
- [API REST](Documentation/AgriMeteo_REST_API_Specification.md)
- [Événements RabbitMQ](Documentation/AgriMeteo_RabbitMQ_Event_Contracts.md)
- [Bases de données](Documentation/AgriMeteo_Database_Design.md)
- [Rapport de tests](Documentation/AgriMeteo_Test_Report.md)
- [Liste de validation et scénario de démonstration](Documentation/AgriMeteo_Validation_Checklist.md)
