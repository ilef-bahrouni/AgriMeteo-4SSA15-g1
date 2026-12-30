# AgriMeteo : conception des bases de données

Chaque service a sa base et son compte. Aucun service ne lit la base d'un autre.

## Choix

| Service | Technologie | Base | Pourquoi |
|---|---|---|---|
| Field Management | MongoDB | `agrimeteo_field_management` | Choix existant de Mohamed ; une parcelle est un document autonome |
| Weather | H2 (fichier) | `weatherdb` | Choix local de Rayen ; données relisibles depuis l'API météo |
| Pest Management | MySQL | `pest_db` | Relations simples ravageur → observations |
| User | MySQL | `user_db` | Données structurées, unicité de l'identifiant et de l'e-mail |
| Irrigation | PostgreSQL | `irrigation_db` | Choix existant d'Ilef ; relations règle → recommandation → plan → relevé |
| Notification | PostgreSQL | `notification_db` | Choix écrit dans la conception d'Ala |
| Sensor & Telemetry | PostgreSQL | `sensor_db` | Profil déjà préparé par Yassine ; index par date suffisants ici |

**InfluxDB** n'a pas été retenu pour les capteurs : il n'est pas dans la stack du cours, et le volume du projet ne le justifie pas.

## Tables et collections

| Base | Table ou collection | Clé | Relations et contraintes |
|---|---|---|---|
| Field | `parcels` | `_id` (texte) | `ownerId` = identifiant Keycloak |
| User | `user_profiles` | `id` | `username` et `email` uniques |
| Weather | `weather` | `id` | `field_id` facultatif |
| Weather | `tracked_fields` | `field_id` | Copie reçue par événement |
| Weather | `weather_forecasts` | `id` | Unique (`field_id`, `forecast_date`) |
| Sensor | `sensors` | `id` | `code` unique |
| Sensor | `measurements` | `id` | Clé étrangère vers `sensors` ; index (`field_id`, `measured_at`) et (`sensor_id`, `measured_at`) |
| Pest | `pest_types` | `id` | `name` unique |
| Pest | `pest_observations` | `id` | `pest_type_id` vérifié par le service |
| Pest | `treatments`, `risk_assessments` | `id` | Aucune |
| Irrigation | `irrigation_rules`, `crop_water_requirements` | `id` | Aucune |
| Irrigation | `irrigation_recommendations` | `id` | Clé étrangère vers `irrigation_rules` |
| Irrigation | `irrigation_plans` | `id` | Clé étrangère vers `irrigation_recommendations` |
| Irrigation | `irrigation_records` | `id` | Clé étrangère vers `irrigation_plans` |
| Irrigation | `irrigation_systems` | `id` | Aucune |
| Irrigation | `field_contexts` | `field_id` | Dernière situation reçue par événement |
| Notification | `notifications` | `id` | Index (`user_id`, `created_at`) |
| Notification | `notification_preferences` | `id` | `user_id` unique |

Les services Weather, Pest, Irrigation et Notification ont aussi `processed_events` (clé `event_id`) pour ignorer les doublons.

## Règles

- `fieldId` et `userId` relient les services sans clé étrangère.
- Le schéma est créé par Hibernate (`ddl-auto=update`). C'est suffisant pour un projet de cours ; en production, il faudrait des migrations Flyway.
- Les mots de passe viennent des variables d'environnement, jamais de Git.
