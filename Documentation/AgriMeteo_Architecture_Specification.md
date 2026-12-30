# AgriMeteo : spécification de l'architecture

## Services

| Service | Port | Responsabilité | Responsable |
|---|---|---|---|
| Field Management | 8082 | Parcelles et propriétaires | Mohamed |
| Weather | 8088 | Relevés, prévisions, alertes météo | Rayen |
| Sensor & Telemetry | 8086 | Capteurs, mesures, état | Yassine |
| Irrigation | 8084 | Règles, plans, recommandations | Ilef |
| Notification | 8085 | Alertes, historique, préférences | Ala |
| Pest Management | 8089 | Ravageurs, observations, traitements, risque | Commun |
| User | 8083 | Profils | Commun |
| API Gateway | 8095 | Entrée unique, sécurité, routage | Commun |
| Eureka | 8761 | Annuaire des services | Commun |

Versions : Java 21, Spring Boot 4.1.3, Spring Cloud 2025.1.5, Angular 21, Keycloak 26.1.

## Diagrammes

Sources PlantUML et images dans `Diagrams/` : architecture physique, architecture logique, couches internes, cas d'utilisation, classes d'analyse et séquence des événements.

## Communication synchrone (OpenFeign, adresse trouvée par Eureka)

| Appelant | Appelé | Endpoint | Pourquoi une réponse immédiate |
|---|---|---|---|
| Sensor | Field | `GET /api/parcels/{id}` | Refuser un capteur sur une parcelle inexistante ou d'autrui |
| Pest | Field | `GET /api/parcels/{id}` | Même contrôle pour observations et traitements |
| Irrigation | Field | `GET /api/parcels/{id}` | Même contrôle pour plans, systèmes et conseils |
| Irrigation | Sensor | `GET /api/measurements/latest/{fieldId}` | Utiliser l'humidité du sol actuelle |

Le JWT de l'utilisateur est transmis au service appelé. Timeouts : 2 s de connexion, 5 s de lecture. Aucune dépendance circulaire entre appels synchrones.

## Communication asynchrone

Voir `AgriMeteo_RabbitMQ_Event_Contracts.md`. Chaîne principale : Field → Weather → Pest → Irrigation → Notification.

## Sécurité

1. **Frontend :** connexion sur la page Keycloak (Authorization Code + PKCE). L'application ne voit jamais le mot de passe.
2. **Gateway :** vérifie le JWT et les règles par URL.
3. **Microservices :** vérifient de nouveau le JWT, le rôle et le propriétaire de la donnée.

Rôles du client `apiGateway` : `admin` et `user`. Un nouvel inscrit reçoit `user`.

## Calcul de la recommandation d'irrigation

Quantité en mm (1 mm = 1 L/m²) :

1. Besoin de la culture (5 mm si elle est inconnue).
2. +10 % par tranche de 5 °C au-dessus de la température optimale.
3. +20 % si le sol est sous le seuil de la règle active.
4. Moins la pluie relevée et prévue.
5. Zéro si l'humidité du sol atteint 60 %.

Ces coefficients sont des valeurs de démonstration, pas des conseils agronomiques validés.

## Décisions

| Décision | Raison |
|---|---|
| Keycloak gère comptes et mots de passe, User Service garde les profils | Keycloak est imposé par le cours |
| Une seule version de Spring Boot | L'équipe en avait quatre ; 4.1.3 était déjà celle de Field et de la Gateway |
| `fieldId` en texte partout | Field utilise MongoDB ; Sensor et Irrigation attendaient un nombre |
| `userId` = nom d'utilisateur Keycloak | Présent dans chaque JWT, lisible dans les événements |
| Frontend sur 4300, Keycloak sur 8180 | 4200 et 8080 sont souvent occupés (Angular, Oracle, Tomcat) |
| Weather sur le port 8088 | 8086 était déjà pris par Sensor |
| `PestRiskAssessed` contient la météo | Irrigation n'a pas à rappeler Weather |
