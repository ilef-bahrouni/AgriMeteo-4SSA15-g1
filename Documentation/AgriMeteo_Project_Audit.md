# AgriMeteo: Project Audit

> État du projet **avant** les travaux du 30 décembre 2026. Pour la situation actuelle, voir `AgriMeteo_Architecture_Specification.md` et `AgriMeteo_Test_Report.md`.

Date: 30 December 2026. Repository: `ilef-bahrouni/AgriMeteo-4SSA15-g1`.
Method: every branch was read (source, configuration, documentation) and compared with the course material.
**Nothing was compiled or run for this audit.** Statements about behaviour come from reading the code.

## 1. State of each service

| Service | Branch | Owner (from commits) | Spring Boot / Java | Database | State |
|---|---|---|---|---|---|
| Field Management | `Filed-Managment-Service` | Mohamed | 4.1.3 / 21 | MongoDB (port 5442) | CRUD, search, validation, Swagger, Eureka. No security, no messaging. |
| Weather | `Weather-Service` | Rayen | 4.2.0 / 21 | Pushed: Redis. Local, unpushed: H2 | Create, read, delete. No update. The unpushed local version adds `/current`, `/history`, 404 handling and tests. |
| Sensor | `Sensor-Service` | Yassine | 3.5.5 / 17 | H2, optional PostgreSQL profile | The most complete: CRUD, measurements, history, simulator, Swagger, error handling. |
| Irrigation | `Irrigation-Service` | Ilef | 4.0.9 / 17 | PostgreSQL | Entities and repositories only. Service classes are empty, and there is no controller and no Eureka client. |
| Notification | `Notification-Service` | Ala | 4.2.0 | None | Empty application. The API contract and diagrams are written. |
| User | `user-service` | Shared | None | None | README only. |
| Pest Management | None | Shared (team decision, 30 December) | None | None | Does not exist. |

## 2. Infrastructure

| Item | State |
|---|---|
| Eureka | Several copies, on Boot 3.5.5 and 4.2.0. The version on `main` is in `eureka-server-temp`. |
| API Gateway | On `main` (port 8095). Routes only to Field Management. A second gateway exists on the Weather branch. |
| RabbitMQ, OpenFeign, Keycloak, Docker | Not present on any branch. |
| Frontend | Angular 21 shell on the Irrigation branch. The page component inspected (irrigation plans) is empty. |

## 3. Problems to fix first

1. **A database password is committed** in Irrigation's `application.properties`, in a public repository. It stays in the Git history even after the file is fixed. Ilef should change it wherever it is used.
2. **Irrigation is not expected to compile.** The interface `Services/CropWaterRequirement` has the same name as the entity it should manage.
3. **Parcel identifiers do not match.** Field Management uses text ids (MongoDB); Sensor and Irrigation store `fieldId` as a number. No service can currently reference a real parcel.
4. **Port 8086 is used twice** on GitHub (Sensor and Weather). The local Weather version moves to 8088.
5. **Weather uses Redis on GitHub**, which is not in the professor's list of databases.
6. The branches have diverged: each carries its own copy of Eureka or the gateway, and Irrigation sits at the repository root instead of `Backend/`.
7. Compiled `target/` files are committed on some branches.

## 4. Requirements imposed by the course

Source: `Presentation_MiniProjet_AWD_2026_2027`, module sheet, workshops.

- One Spring Boot microservice per student, each with its own database.
- Spring Cloud Gateway, Eureka, **Keycloak**, Docker and Docker Compose.
- Databases: H2, MySQL, and MongoDB or PostgreSQL for the shared advanced service.
- Synchronous calls with OpenFeign, asynchronous messaging with RabbitMQ.
- Swagger documentation, and a README explaining how to start the project.
- A `docker-compose` file that starts everything.
- **Individual grading**, with regular commits by every member and individual questions at the defence.
- AI assistants are encouraged, provided students check the result and can explain it.

## 5. Where the written brief differs from the course

| Brief | Course | Decision |
|---|---|---|
| User Service handles login and passwords | Keycloak is mandatory | Keycloak handles login, passwords and roles. User Service keeps profiles. |
| InfluxDB for Sensor | Not in the stack | PostgreSQL, which Yassine already prepared. |
| Six business services | Four individual services plus one shared | Kept. Pest Management and User are shared work. |
| A different database everywhere | One database per service | Independent databases, no extra technologies. |

## 6. Target databases and ports

| Component | Port | Database |
|---|---|---|
| Eureka | 8761 | None |
| API Gateway | 8095 | None |
| Keycloak | 8080 | Its own |
| RabbitMQ | 5672 / 15672 | None |
| Field Management | 8082 | MongoDB |
| User | 8083 | MySQL |
| Irrigation | 8084 | PostgreSQL |
| Notification | 8085 | PostgreSQL (Ala's written design) |
| Sensor | 8086 | PostgreSQL |
| Pest Management | 8089 | MySQL |
| Weather | 8088 | H2 (Rayen's local version) |

Port 8087 stays free for the second Field Management instance used in the load-balancing demonstration.

## 7. Target communication

- **RabbitMQ:** Field → Weather (`FieldConfigured`) → Pest (`FieldWeatherUpdated`) → Irrigation (`PestRiskAssessed`) → Notification (`AlertReadyToSend`).
- **OpenFeign:** Sensor → Field (does the parcel exist?), Irrigation → Sensor (latest soil conditions), Notification → User (profile).
- Consumers declare their own queues, as taught in the RabbitMQ lesson. Failed messages go to a dead-letter queue, and each event id is processed only once.

## 8. Course material read

- **Read in full:** mini-project presentation, module sheet, and the Eureka, Actuator, Gateway, OpenFeign, RabbitMQ and Keycloak workshops, plus the RabbitMQ and Keycloak lessons.
- **Read, with short lines filtered out:** chapters 5 and 6.
- **Blackboard, chapter 9 (Docker):** the two open lessons, and pages 1 to 4 of the 15-page workshop 8.
- **Not available:** the Docker Compose lesson, workshop 9 and the course support are locked on Blackboard.
- **Not read yet:** chapters 1 to 3, chapter 4 (Eureka lesson), workshop 1, and the contents of the example projects in the `.zip` and `.rar` files.
