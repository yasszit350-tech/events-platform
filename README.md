# Events Platform

Projet pédagogique Spring Boot en architecture microservices pour gérer un catalogue d'événements, les réservations et l'émission de billets.

## Architecture

| Service | Port | Entité principale | Responsabilité |
|---|---:|---|---|
| `auth-service` | 8080 | Utilisateur de démonstration (configuration) | Authentification et émission des JWT |
| `catalog-service` | 8081 | `Event` | Création et consultation d'événements |
| `booking-service` | 8082 | `Booking` | Réservation, validation synchrone du catalogue et publication d'un événement |
| `ticket-service` | 8083 | `Ticket` | Consommation RabbitMQ et création idempotente de billets |

Les trois services métier ont chacun une base PostgreSQL dédiée et leurs propres migrations Flyway. `security-common` centralise la configuration de validation JWT des services protégés.

## Démarrer

Prérequis : Docker avec Docker Compose. Depuis la racine du dépôt :

```bash
docker compose up --build
```

Les services et bases sont initialisés automatiquement. RabbitMQ Management est accessible sur `http://localhost:15672` (`guest` / `guest`). Pour arrêter : `docker compose down`. Pour supprimer également les données locales : `docker compose down -v`.

Les valeurs par défaut (`demo` / `change-me`, clé JWT et mots de passe locaux) sont réservées à la démonstration. Avant tout déploiement, définir `APP_USERNAME`, `APP_PASSWORD` et une clé `JWT_SECRET` aléatoire Base64 d'au moins 32 octets. Exemple de génération : `openssl rand -base64 32`.

## Parcours API

Toutes les routes métier nécessitent `Authorization: Bearer <token>`.

1. Obtenir un token :

```bash
curl -X POST http://localhost:8080/api/auth/token -H "Content-Type: application/json" -d '{"username":"demo","password":"change-me"}'
```

2. Créer un événement (`startsAt` au format ISO `yyyy-MM-ddTHH:mm:ss`) :

```bash
curl -X POST http://localhost:8081/api/events -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" -d '{"title":"Concert de printemps","venue":"Salle Atlas","startsAt":"2027-04-18T20:00:00","capacity":250}'
```

3. Créer une réservation (l'appel à `catalog-service` vérifie d'abord que l'événement existe) :

```bash
curl -X POST http://localhost:8082/api/bookings -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" -d '{"eventId":1,"customerEmail":"samira@example.com"}'
```

4. Après consommation du message `booking.created`, consulter le billet :

```bash
curl http://localhost:8083/api/tickets -H "Authorization: Bearer TOKEN"
```

Autres routes : `GET /api/events`, `GET /api/events/{id}`, `GET /api/bookings`. Les endpoints de santé Actuator `/actuator/health` sont publics.

## Arborescence

```text
auth-service/       émission JWT
catalog-service/    événements + Flyway V1
booking-service/    réservations + appel HTTP + publication RabbitMQ + Flyway V1
ticket-service/     consommateur RabbitMQ + billets + Flyway V1
security-common/    validation JWT réutilisée
infra/postgres/     création des bases PostgreSQL
docs/               rapport technique
```

## Rapport technique

Consulter [docs/rapport-technique.md](docs/rapport-technique.md) pour la description fonctionnelle, les choix d'architecture, les flux de communication, les migrations et la sécurité.
