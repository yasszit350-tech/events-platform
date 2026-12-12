# Rapport technique — Events Platform

**Projet :** application de gestion d'événements en architecture microservices  
**Technologies :** Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA, Flyway, PostgreSQL, RabbitMQ, Docker Compose  
**Auteur :** à compléter  
**Date :** à compléter

## 1. Présentation

L'application permet de publier des événements, de réserver une place et d'émettre un billet. Le découpage en services sépare le catalogue, les réservations et les billets. Un service d'authentification délivre les jetons JWT utilisés par les API.

## 2. Architecture

```mermaid
flowchart LR
  Client[Client REST] --> Auth[auth-service :8080]
  Client --> Catalog[catalog-service :8081]
  Client --> Booking[booking-service :8082]
  Client --> Ticket[ticket-service :8083]
  Booking -- "HTTP synchrone + JWT" --> Catalog
  Booking -- "booking.created" --> MQ[(RabbitMQ)]
  MQ --> Ticket
  Catalog --> DB1[(catalog_db)]
  Booking --> DB2[(booking_db)]
  Ticket --> DB3[(ticket_db)]
```

| Service | Modèle métier | Stockage |
|---|---|---|
| Catalogue | Événement : titre, lieu, date, capacité | `catalog_db.events` |
| Réservation | Réservation : événement, email client, date de création | `booking_db.bookings` |
| Billetterie | Billet : réservation, événement, email client, date d'émission | `ticket_db.tickets` |

Chaque service métier possède son schéma de persistance logique indépendant. Les bases séparées évitent le partage direct des tables et la dépendance à un modèle de données commun.

## 3. Communication inter-services

### 3.1 Communication synchrone

Lors d'un `POST /api/bookings`, `booking-service` appelle `GET /api/events/{id}` sur `catalog-service` avant de sauvegarder. Le jeton Bearer reçu du client est relayé à l'appel catalogue. Si l'événement n'existe pas ou que le catalogue est inaccessible, la réservation est rejetée. La réponse de réservation est un DTO (`BookingResponse`) distinct de l'entité JPA.

### 3.2 Communication asynchrone

Après l'enregistrement d'une réservation, `booking-service` publie le message JSON `booking.created` dans une file RabbitMQ durable. `ticket-service` consomme le message et crée un billet. `booking_id` est unique en base et vérifié à la consommation, ce qui rend le traitement répétable en cas de livraison au moins une fois.

```mermaid
sequenceDiagram
  participant C as Client
  participant B as booking-service
  participant E as catalog-service
  participant Q as RabbitMQ
  participant T as ticket-service
  C->>B: POST /api/bookings + JWT
  B->>E: GET /api/events/{id} + JWT
  E-->>B: détails de l'événement
  B->>B: sauvegarde Booking
  B->>Q: publie booking.created
  B-->>C: DTO BookingResponse
  Q->>T: livre booking.created
  T->>T: crée Ticket (idempotent)
```

## 4. Persistance et migrations

Hibernate est configuré avec `ddl-auto=validate` : il vérifie le schéma mais ne le crée pas. Flyway applique les scripts versionnés au démarrage de chaque service :

- `catalog-service/src/main/resources/db/migration/V1__create_events.sql`
- `booking-service/src/main/resources/db/migration/V1__create_bookings.sql`
- `ticket-service/src/main/resources/db/migration/V1__create_tickets.sql`

Les bases `catalog_db`, `booking_db` et `ticket_db` sont créées au démarrage PostgreSQL par `infra/postgres/init.sql`.

## 5. Sécurité JWT

`auth-service` expose `POST /api/auth/token`. Pour cette démonstration, le couple de compte est configuré par variables d'environnement. Après validation, un JWT signé en HS256 est délivré avec sujet, émetteur et expiration d'une heure. `security-common` configure les trois services métier comme Resource Servers : les routes API demandent un JWT Bearer signé avec la même clé. Les endpoints de santé restent publics.

Le secret de démonstration fourni dans Compose ne doit jamais être utilisé en production. Il faut le remplacer par une valeur aléatoire suffisamment longue, la fournir via un gestionnaire de secrets et imposer HTTPS. Dans une évolution du projet, l'identité pourrait être externalisée vers Keycloak et les comptes persistés avec hachage de mot de passe.

## 6. Démarrage et démonstration

Exécuter `docker compose up --build`, puis suivre les commandes API du README : obtenir un jeton, créer un événement, réserver, puis consulter les billets. RabbitMQ Management est disponible sur le port 15672. Les journaux des services permettent de suivre la consommation du message.

## 7. Limites et pistes d'amélioration

- La réservation ne décrémente pas encore la capacité de l'événement : la validation actuelle vérifie l'existence de l'événement, pas le stock concurrentiel.
- La publication RabbitMQ suit directement la sauvegarde relationnelle. Pour garantir l'atomicité entre base et message en production, adopter le pattern Transactional Outbox et prévoir une stratégie de retry / dead-letter queue.
- Le compte de démonstration est configuré par variables d'environnement et non par une table utilisateur.
- Ajouter validation Bean Validation, journalisation structurée, métriques, tests d'intégration avec Testcontainers et une gateway TLS ferait évoluer la qualité de production.

## 8. Conclusion

Le projet démontre trois microservices métier avec bases et migrations indépendantes, un échange HTTP synchrone, un flux événementiel RabbitMQ, un DTO entre présentation et métier et une authentification JWT partagée.
