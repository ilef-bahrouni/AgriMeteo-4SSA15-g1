# AgriMeteo : guide de démarrage

## Prérequis

- Docker Desktop démarré, avec environ 6 Go de mémoire disponibles.
- Un JDK 21 (`JAVA_HOME` défini).
- Les ports 4300, 8180, 8095, 8761 et 15672 libres.

## Démarrer

Sous Windows, depuis la racine du projet :

```bat
copy .env.example .env
notepad .env
build-all.cmd
docker compose up -d --build
```

Sous Linux ou Mac : `cp .env.example .env`, puis `sh build-all.sh`, puis la même commande Docker.

Dans `.env`, remplacez chaque valeur `changeme` par un mot de passe en lettres et chiffres. Le premier démarrage télécharge les images : comptez plusieurs minutes. Attendez ensuite que les 8 applications soient `UP` dans Eureka.

## Adresses

| Page | Adresse | Compte |
|---|---|---|
| Application | http://localhost:4300 | `ahmed` (admin) ou `amine` (agriculteur) |
| Swagger de tous les services | http://localhost:8095/swagger-ui.html | Coller un token |
| Eureka | http://localhost:8761 | Aucun |
| RabbitMQ | http://localhost:15672 | `RABBITMQ_USERNAME` |
| Keycloak | http://localhost:8180 | `KEYCLOAK_ADMIN` |

Mots de passe d'ahmed et d'amine : `DEMO_ADMIN_PASSWORD` et `DEMO_USER_PASSWORD` dans `.env`.

## Obtenir un token dans Postman

`POST http://localhost:8180/realms/agrimeteo/protocol/openid-connect/token`, corps `x-www-form-urlencoded` :

| Clé | Valeur |
|---|---|
| grant_type | password |
| client_id | apiGateway |
| client_secret | valeur de `GATEWAY_CLIENT_SECRET` |
| username | amine |
| password | valeur de `DEMO_USER_PASSWORD` |

## Ordre de démarrage

Docker Compose attend que RabbitMQ et les bases soient prêts, puis lance les services. Aucun ordre à respecter à la main.

## En cas de problème

| Symptôme | Solution |
|---|---|
| `target/...jar not found` | Lancer `build-all.cmd` avant Docker |
| 503 juste après le démarrage | Attendre que le service soit `UP` dans Eureka |
| 401 avec un token | Token expiré (5 minutes) : en demander un nouveau |
| Mot de passe refusé après un changement de `.env` | Les bases gardent l'ancien : `docker compose down -v`, puis relancer (**efface toutes les données**) |
| Port 15672 déjà utilisé par un RabbitMQ local | Ajouter `RABBITMQ_UI_PORT=15673` dans `.env` |
| Autre port déjà utilisé | Arrêter XAMPP ou l'autre programme qui l'occupe |
| Voir les logs d'un service | `docker compose logs -f weather-service` |

`docker compose down` recrée ensuite Keycloak à partir du fichier du realm : les comptes créés par inscription sont perdus.

## Démontrer le load balancing

```bat
docker compose up -d --scale field-management-service=2
```

Appelez plusieurs fois `GET /api/parcels`, puis `docker compose logs field-management-service` : les deux conteneurs répondent à tour de rôle. Pour l'algorithme Random, ajoutez `LB_ALGORITHM: random` à l'environnement de `api-gateway`.
