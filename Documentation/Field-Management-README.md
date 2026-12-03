# AgriMeteo - Field Management Service

## 1. Overview

The Field Management Service is responsible for managing
agricultural parcels within the AgriMeteo microservices
architecture.

It provides REST APIs for creating, retrieving, updating,
deleting and searching agricultural parcels.

## 2. Technologies

- Java 21
- Spring Boot
- Spring Cloud
- Spring Data MongoDB
- Netflix Eureka
- Spring Cloud Gateway WebFlux
- Spring Cloud LoadBalancer
- Swagger / OpenAPI
- Maven
- Postman
- Git and GitHub

## 3. Architecture and Ports

| Component | Port |
|---|---:|
| Eureka Server | 8761 |
| API Gateway | 8095 |
| Field Management - Instance 1 | 8082 |
| Field Management - Instance 2 | 8087 |
| MongoDB | 5442 |

Database: agrimeteo_field_management

Collection: parcels

The API Gateway receives client requests and uses Eureka
and Spring Cloud LoadBalancer to discover and select
available Field Management instances.

## 4. REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/parcels | Create a parcel |
| GET | /api/parcels | Retrieve all parcels |
| GET | /api/parcels/{id} | Retrieve a parcel by ID |
| PUT | /api/parcels/{id} | Update a parcel |
| DELETE | /api/parcels/{id} | Delete a parcel |
| GET | /api/parcels/owner/{ownerId} | Filter by owner |
| GET | /api/parcels/crop/{cropType} | Filter by crop |
| GET | /api/parcels/search?name= | Search by name |

## 5. API Gateway Routing

### Static Routing

URL:
http://localhost:8095/static/api/parcels

Fixed destination:
http://localhost:8082

### Dynamic Routing

URL:
http://localhost:8095/api/parcels

Destination:
lb://field-management-service

Dynamic routing uses Eureka service discovery and
Spring Cloud LoadBalancer.

## 6. Load Balancing

Two algorithms are supported:

- Round Robin
- Random

The algorithm can be selected in the API Gateway
application.properties file.

Default configuration:

agrimeteo.loadbalancer.algorithm=round-robin

Random configuration:

agrimeteo.loadbalancer.algorithm=random

Restart API Gateway after changing the configuration.

The X-Instance-Port response header identifies the
Field Management instance that processed each request.

## 7. Swagger and OpenAPI

Individual Swagger:
http://localhost:8082/swagger-ui.html

Centralized Swagger:
http://localhost:8095/swagger-ui.html

Gateway OpenAPI endpoint:
http://localhost:8095/field-management/v3/api-docs

Centralized Swagger currently exposes the Field Management
API and can be extended to include other microservices.

## 8. Starting the Applications

Prerequisites:
- Java 21
- MongoDB running on port 5442
- Maven Wrapper

### Terminal 1 - Eureka Server

Directory:
Backend/eureka-server/eureka-server-temp

Command:
.\mvnw.cmd spring-boot:run

### Terminal 2 - Field Management Instance 1

Directory:
Backend/field-management-service

Command:
.\mvnw.cmd spring-boot:run

### Terminal 3 - API Gateway

Directory:
Backend/api-gateway/api-gateway

Command:
.\mvnw.cmd spring-boot:run

### Terminal 4 - Field Management Instance 2

Directory:
Backend/field-management-service

Command:
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8087"

### Terminal 5 - Testing

Execute API requests using PowerShell or Postman.

## 9. Test Results

| Test | Result |
|---|---|
| Postman assertions | 20/20 passed |
| Static routing | 10/10 successful requests |
| Round Robin | 10/10 successful requests |
| Random load balancing | 20/20 successful requests |
| Configurable Round Robin | 6/6 successful requests |
| Configurable Random | 20/20 successful requests |
| Centralized Swagger | HTTP 200 |
| MongoDB integration | Validated |
| Eureka service registration | Validated |

### Load Balancing Distribution

| Algorithm | Requests | Port 8082 | Port 8087 |
|---|---:|---:|---:|
| Static routing | 10 | 10 | 0 |
| Round Robin | 10 | 5 | 5 |
| Random | 20 | 11 | 9 |
| Configurable Round Robin | 6 | 3 | 3 |
| Configurable Random | 20 | 10 | 10 |

## 10. Postman Collection

The exported Postman collection is available at:

Documentation/Postman/AgriMeteo-Field-Management.postman_collection.json

Use port 8082 for direct service testing or port 8095
for API Gateway testing.

## 11. GitHub Integration

Development branch: Filed-Managment-Service

The Field Management implementation, Eureka corrections
and API Gateway implementation are maintained in separate
Git commits for easier team integration and review.

Integration with the remaining AgriMeteo microservices
will be coordinated with the other team members.

## 12. Current Limitations

- Authentication and authorization are not yet integrated.
- Centralized Swagger currently exposes Field Management.
- The configuration is intended for local development.
- Full integration with the other microservices remains
  a group task.