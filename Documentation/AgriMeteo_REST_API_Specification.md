# AgriMeteo : spécification de l'API REST

Toutes les requêtes passent par la Gateway : `http://localhost:8095`. Tableaux générés à partir des contrats OpenAPI des services démarrés.

- **Authentification :** en-tête `Authorization: Bearer <token Keycloak>`.
- **Propriété des données :** un agriculteur (`user`) ne voit que ses données ; un `admin` voit tout.
- **Erreurs :** format Problem Details (`title`, `status`, `detail`, et `errors` par champ pour la validation).

| Code | Signification |
|---|---|
| 200 / 201 / 204 | Succès / créé / supprimé |
| 400 | Données invalides |
| 401 | Token absent, expiré ou invalide |
| 403 | Rôle insuffisant ou donnée d'un autre utilisateur |
| 404 | Ressource introuvable |
| 409 | Conflit : doublon, capteur inactif, élément utilisé ailleurs |
| 502 / 503 | Réponse distante illisible / service indisponible |

Swagger unifié : `http://localhost:8095/swagger-ui.html`

## Field Management

| Méthode | Chemin | Corps | Réponse | Accès |
|---|---|---|---|---|
| GET | `/api/parcels` | - | liste de ParcelResponse | user, admin |
| POST | `/api/parcels` | ParcelRequest | ParcelResponse | user, admin |
| GET | `/api/parcels/crop/{cropType}` | - | liste de ParcelResponse | user, admin |
| GET | `/api/parcels/owner/{ownerId}` | - | liste de ParcelResponse | user, admin |
| GET | `/api/parcels/search` | - | liste de ParcelResponse | user, admin |
| GET | `/api/parcels/{id}` | - | ParcelResponse | user, admin |
| PUT | `/api/parcels/{id}` | ParcelRequest | ParcelResponse | user, admin |
| DELETE | `/api/parcels/{id}` | - | - | user, admin |

Modèles (* = obligatoire) :

- `ParcelRequest` : name*, description, location*, latitude*, longitude*, surfaceHectares*, soilType*, cropType*, ownerId
- `ParcelResponse` : id, name, description, location, latitude, longitude, surfaceHectares, soilType, cropType, ownerId, createdAt, updatedAt

## Weather

| Méthode | Chemin | Corps | Réponse | Accès |
|---|---|---|---|---|
| GET | `/api/weather` | - | liste de Weather | user, admin |
| POST | `/api/weather` | Weather | Weather | user, admin |
| GET | `/api/weather/current` | - | Weather | user, admin |
| GET | `/api/weather/fields` | - | liste de TrackedField | user, admin |
| GET | `/api/weather/fields/{fieldId}/forecast` | - | liste de WeatherForecast | user, admin |
| GET | `/api/weather/fields/{fieldId}/history` | - | liste de Weather | user, admin |
| POST | `/api/weather/fields/{fieldId}/refresh` | - | Weather | user, admin |
| GET | `/api/weather/history` | - | liste de Weather | user, admin |
| GET | `/api/weather/{id}` | - | Weather | user, admin |
| PUT | `/api/weather/{id}` | Weather | Weather | admin |
| DELETE | `/api/weather/{id}` | - | - | admin |

Modèles (* = obligatoire) :

- `Weather` : id, localisation*, temperature*, humidite*, vitesseVent*, description*, dateHeure, fieldId, userId, pluie, source
- `TrackedField` : fieldId, userId, name, location, latitude, longitude, cropType
- `WeatherForecast` : fieldId, date, temperatureMin, temperatureMax, pluie, ventMax, source, id

## Pest Management

| Méthode | Chemin | Corps | Réponse | Accès |
|---|---|---|---|---|
| GET | `/api/pests/observations` | - | liste de PestObservation | user, admin |
| POST | `/api/pests/observations` | PestObservation | PestObservation | user, admin |
| GET | `/api/pests/observations/{id}` | - | PestObservation | user, admin |
| PUT | `/api/pests/observations/{id}` | PestObservation | PestObservation | user, admin |
| DELETE | `/api/pests/observations/{id}` | - | - | user, admin |
| GET | `/api/pests/risks` | - | liste de RiskAssessment | user, admin |
| GET | `/api/pests/treatments` | - | liste de Treatment | user, admin |
| POST | `/api/pests/treatments` | Treatment | Treatment | user, admin |
| GET | `/api/pests/treatments/{id}` | - | Treatment | user, admin |
| PUT | `/api/pests/treatments/{id}` | Treatment | Treatment | user, admin |
| DELETE | `/api/pests/treatments/{id}` | - | - | user, admin |
| GET | `/api/pests/types` | - | liste de PestType | user, admin |
| POST | `/api/pests/types` | PestType | PestType | admin |
| GET | `/api/pests/types/{id}` | - | PestType | user, admin |
| PUT | `/api/pests/types/{id}` | PestType | PestType | admin |
| DELETE | `/api/pests/types/{id}` | - | - | admin |

Modèles (* = obligatoire) :

- `PestType` : id, name*, description, minTemperature*, maxTemperature*, minHumidity*, recommendedTreatment
- `Treatment` : id, fieldId*, userId, product*, sprayDate*, waitingHours*, status
- `PestObservation` : id, fieldId*, userId, pestTypeId*, severity*, notes, observedAt
- `RiskAssessment` : id, fieldId, userId, fieldName, cropType, riskLevel, pestName, recommendation, temperature, humidity, assessedAt

## Irrigation

| Méthode | Chemin | Corps | Réponse | Accès |
|---|---|---|---|---|
| GET | `/api/irrigation/crop-requirements` | - | liste de CropWaterRequirement | user, admin |
| POST | `/api/irrigation/crop-requirements` | CropWaterRequirement | CropWaterRequirement | admin |
| GET | `/api/irrigation/crop-requirements/{id}` | - | CropWaterRequirement | user, admin |
| PUT | `/api/irrigation/crop-requirements/{id}` | CropWaterRequirement | CropWaterRequirement | admin |
| DELETE | `/api/irrigation/crop-requirements/{id}` | - | - | admin |
| GET | `/api/irrigation/plans` | - | liste de IrrigationPlan | user, admin |
| POST | `/api/irrigation/plans` | IrrigationPlan | IrrigationPlan | user, admin |
| GET | `/api/irrigation/plans/{id}` | - | IrrigationPlan | user, admin |
| PUT | `/api/irrigation/plans/{id}` | IrrigationPlan | IrrigationPlan | user, admin |
| DELETE | `/api/irrigation/plans/{id}` | - | - | user, admin |
| GET | `/api/irrigation/recommendations` | - | liste de IrrigationRecommendation | user, admin |
| POST | `/api/irrigation/recommendations/generate/{fieldId}` | - | IrrigationRecommendation | user, admin |
| GET | `/api/irrigation/recommendations/{id}` | - | IrrigationRecommendation | user, admin |
| DELETE | `/api/irrigation/recommendations/{id}` | - | - | user, admin |
| PATCH | `/api/irrigation/recommendations/{id}/status` | - | IrrigationRecommendation | user, admin |
| GET | `/api/irrigation/records` | - | liste de IrrigationRecord | user, admin |
| POST | `/api/irrigation/records` | IrrigationRecord | IrrigationRecord | user, admin |
| GET | `/api/irrigation/records/{id}` | - | IrrigationRecord | user, admin |
| PUT | `/api/irrigation/records/{id}` | IrrigationRecord | IrrigationRecord | user, admin |
| DELETE | `/api/irrigation/records/{id}` | - | - | user, admin |
| GET | `/api/irrigation/rules` | - | liste de IrrigationRule | user, admin |
| POST | `/api/irrigation/rules` | IrrigationRule | IrrigationRule | admin |
| GET | `/api/irrigation/rules/{id}` | - | IrrigationRule | user, admin |
| PUT | `/api/irrigation/rules/{id}` | IrrigationRule | IrrigationRule | admin |
| DELETE | `/api/irrigation/rules/{id}` | - | - | admin |
| GET | `/api/irrigation/systems` | - | liste de IrrigationSystem | user, admin |
| POST | `/api/irrigation/systems` | IrrigationSystem | IrrigationSystem | user, admin |
| GET | `/api/irrigation/systems/{id}` | - | IrrigationSystem | user, admin |
| PUT | `/api/irrigation/systems/{id}` | IrrigationSystem | IrrigationSystem | user, admin |
| DELETE | `/api/irrigation/systems/{id}` | - | - | user, admin |

Modèles (* = obligatoire) :

- `IrrigationSystem` : id, fieldId*, userId, systemName*, irrigationMethod*, capacity, efficiency, status, installationDate
- `IrrigationRule` : id, name*, description, temperatureThreshold, humidityThreshold, soilMoistureThreshold*, active
- `IrrigationRecord` : id, irrigationDate*, waterQuantity*, duration, notes, status, irrigationPlanId*
- `IrrigationPlan` : id, fieldId*, userId, startDate*, endDate*, waterQuantity*, description, status, recommendationId
- `CropWaterRequirement` : id, cropType*, growthStage, waterRequirementPerDay*, optimalTemperature, optimalHumidity, description
- `IrrigationRecommendation` : id, description, recommendedWaterQuantity, recommendationDate, status, fieldId, fieldName, userId, priority, origin, notified

## Notification

| Méthode | Chemin | Corps | Réponse | Accès |
|---|---|---|---|---|
| GET | `/api/notifications` | - | liste de Notification | user, admin |
| POST | `/api/notifications` | NotificationRequest | Notification | admin |
| GET | `/api/notifications/preferences/{userId}` | - | NotificationPreference | user, admin |
| PUT | `/api/notifications/preferences/{userId}` | PreferenceRequest | NotificationPreference | user, admin |
| GET | `/api/notifications/user/{userId}` | - | liste de Notification | user, admin |
| GET | `/api/notifications/{id}` | - | Notification | user, admin |
| PUT | `/api/notifications/{id}` | NotificationRequest | Notification | admin |
| DELETE | `/api/notifications/{id}` | - | - | user, admin |
| PATCH | `/api/notifications/{id}/read` | - | Notification | user, admin |

Modèles (* = obligatoire) :

- `NotificationRequest` : userId*, title*, message*, type*
- `Notification` : id, userId, title, message, type, status, priority, fieldId, createdAt
- `PreferenceRequest` : weatherAlerts*, irrigationAlerts*, pestAlerts*, sensorAlerts*, channel
- `NotificationPreference` : userId, id, weatherAlerts, irrigationAlerts, pestAlerts, sensorAlerts, channel

## Sensor & Telemetry

| Méthode | Chemin | Corps | Réponse | Accès |
|---|---|---|---|---|
| GET | `/api/measurements/history` | - | liste de MeasurementResponse | user, admin |
| GET | `/api/measurements/latest/{fieldId}` | - | FieldConditionsResponse | user, admin |
| GET | `/api/measurements/{id}` | - | MeasurementResponse | user, admin |
| GET | `/api/sensors` | - | liste de SensorResponse | user, admin |
| POST | `/api/sensors` | SensorRequest | SensorResponse | user, admin |
| GET | `/api/sensors/{id}` | - | SensorResponse | user, admin |
| PUT | `/api/sensors/{id}` | SensorRequest | SensorResponse | user, admin |
| DELETE | `/api/sensors/{id}` | - | - | user, admin |
| GET | `/api/sensors/{id}/measurements` | - | liste de MeasurementResponse | user, admin |
| POST | `/api/sensors/{id}/measurements` | MeasurementRequest | MeasurementResponse | user, admin |

Modèles (* = obligatoire) :

- `SensorRequest` : code*, type*, fieldId*, status, installedAt
- `SensorResponse` : id, code, type, unit, fieldId, status, installedAt
- `MeasurementRequest` : value*, measuredAt
- `MeasurementResponse` : id, sensorId, fieldId, type, value, unit, measuredAt
- `FieldConditionsResponse` : fieldId, soilMoisture, soilTemperature, airHumidity, airTemperature, measuredAt

## User

| Méthode | Chemin | Corps | Réponse | Accès |
|---|---|---|---|---|
| GET | `/api/users` | - | liste de UserProfileResponse | admin |
| POST | `/api/users` | UserProfileRequest | UserProfileResponse | admin |
| GET | `/api/users/me` | - | UserProfileResponse | user, admin |
| GET | `/api/users/{id}` | - | UserProfileResponse | user, admin |
| PUT | `/api/users/{id}` | UserProfileRequest | UserProfileResponse | user, admin |
| DELETE | `/api/users/{id}` | - | - | admin |

Modèles (* = obligatoire) :

- `UserProfileRequest` : username, email*, fullName*, phone, region, active
- `UserProfileResponse` : id, username, email, fullName, phone, region, active, createdAt