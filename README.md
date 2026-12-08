# Notification Service (Spring Boot)

Software Engineering course project, Instituto Politécnico de Portalegre (2026/2027).

A service that creates notifications for recipients, stores them in MySQL and sends them by e-mail. It offers a REST API and a server-rendered web UI.

## Stack

Java, Spring Boot (Web MVC, Data JPA, Validation, Mail, Thymeleaf), MySQL, Maven, JUnit.

## Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/notifications` | Create a notification |
| `POST` | `/api/notifications/{id}/send` | Send a notification by e-mail |
| `GET` | `/api/notifications` | List notifications |
| `GET` | `/api/notifications/{id}` | Get one notification |
| `GET` | `/notifications` | Web UI: list, create and view notifications |

## Configuration

Credentials are read from environment variables:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/notification_db` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | (empty) |
| `MAIL_USERNAME` | (empty) |
| `MAIL_PASSWORD` | (empty) |

## Run

```bash
./mvnw spring-boot:run
./mvnw test
```

Design documents (architectural decisions, class and component diagrams) are in `docs/`.
