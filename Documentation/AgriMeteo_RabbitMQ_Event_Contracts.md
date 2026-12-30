# AgriMeteo : contrats des événements RabbitMQ

- **Exchange :** `agrimeteo.events` (topic, durable). Le producteur ne connaît jamais les queues.
- **Queues :** durables, déclarées par le consommateur, comme dans le cours.
- **Dead-letter :** chaque queue `X` a une queue `X.dlq`, reliée par l'exchange `agrimeteo.dlx`.

## Enveloppe commune

```json
{ "eventId": "uuid", "eventType": "FieldConfigured", "timestamp": "2026-12-30T20:00:00Z", "version": 1, "data": { } }
```

## Événements

| Événement | Producteur → consommateur | Routing key | Queue | Déclencheur |
|---|---|---|---|---|
| `FieldConfigured` | Field → Weather | `field.configured` | `weather.field-configured` | Parcelle créée ou modifiée |
| `FieldDeleted` | Field → Weather | `field.deleted` | `weather.field-deleted` | Parcelle supprimée |
| `FieldWeatherUpdated` | Weather → Pest | `field.weather.updated` | `pest.field-weather-updated` | Météo relue : événement, bouton, ou toutes les 30 min |
| `PestRiskAssessed` | Pest → Irrigation | `pest.risk.assessed` | `irrigation.pest-risk-assessed` | Risque évalué |
| `AlertReadyToSend` | Irrigation → Notification | `alert.ready` | `notification.alert-ready` | Recommandation calculée |
| `NotificationSent` | Notification → Irrigation | `notification.sent` | `irrigation.notification-sent` | Notification d'irrigation enregistrée |
| `SensorReadingRecorded` | Sensor → Irrigation | `sensor.reading.recorded` | `irrigation.sensor-reading` | Mesure enregistrée |
| `SensorStatusChanged` | Sensor → Notification | `sensor.status.changed` | `notification.sensor-status` | Changement d'état d'un capteur |
| `SensorRegistered` | Sensor → aucun | `sensor.registered` | Aucune | Capteur créé |

`SensorRegistered` est publié sans consommateur : aucun service n'en a besoin aujourd'hui, donc RabbitMQ l'ignore.

## Contenu de `data`

| Événement | Champs |
|---|---|
| `FieldConfigured` | fieldId, userId, name, location, latitude, longitude, cropType, surfaceHectares |
| `FieldDeleted` | fieldId, userId |
| `FieldWeatherUpdated` | fieldId, userId, fieldName, cropType, temperature, humidity, rainfall, windSpeed, forecastRainfall, alerts, source |
| `PestRiskAssessed` | fieldId, userId, fieldName, cropType, pestRiskLevel, pestType, treatmentInformation, sprayBlockedUntil, temperature, humidity, rainfall, forecastRainfall, weatherAlerts |
| `AlertReadyToSend` | userId, fieldId, fieldName, recommendationId, irrigationRecommendation, pestAlert, weatherAlerts, priority |
| `NotificationSent` | notificationId, userId, recommendationId |
| `SensorReadingRecorded` | sensorId, type, fieldId, userId, value, unit, measuredAt |
| `SensorStatusChanged` | sensorId, code, fieldId, userId, oldStatus, newStatus |
| `SensorRegistered` | sensorId, code, type, fieldId, userId |

## Fiabilité

- **Acquittement :** envoyé seulement si le traitement se termine sans erreur.
- **Nouveaux essais :** 3 essais au total, puis le message part dans la dead-letter queue.
- **Doublons :** les événements qui créent des données notent leur `eventId` dans `processed_events`, dans la même transaction. Une deuxième livraison est ignorée.
- **Publication :** faite après le commit en base, pour ne jamais annoncer une donnée annulée.

## Limites connues

- **Pas d'outbox :** si RabbitMQ est arrêté au moment exact de la publication, l'événement est perdu. L'erreur est écrite dans les logs.
- **Pas d'événement `NotificationFailed` :** le seul canal est l'application, donc une notification est soit enregistrée, soit rejouée.
- Les messages en dead-letter queue doivent être examinés à la main dans la console RabbitMQ.
