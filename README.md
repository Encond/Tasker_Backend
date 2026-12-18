# Tasker

**Personal Goal & Task Management Backend**

A RESTful backend application for personal goal tracking and task management, built with Java 25 and Spring Boot 4.

---

## Overview

Tasker is a backend application designed to help users organize personal goals, break them down into manageable tasks, and track their progress.

The application follows a hierarchical structure in which each account can manage multiple goals, and each goal can contain multiple tasks. It provides functionality for task prioritization, completion tracking, progress calculation, and dashboard statistics.

The project also implements multiple authentication mechanisms, including email and password authentication, passwordless authentication using one-time codes, and OAuth2 integration.

Tasker was developed as a backend engineering project focused on core Spring Boot concepts, application architecture, REST API development, authentication, database interactions, and business logic.

The project emphasizes implementing essential backend functionality through a straightforward and maintainable architecture, while intentionally keeping certain production-oriented practices and infrastructure outside its scope.

Its architecture can be extended with additional capabilities as the project evolves.

---

## UI/UX Design

The application's interface was designed in Figma, providing a visual foundation for the project and defining its intended user experience.

The design is kept private and is not publicly shared.

---

## Features

### Goal Management

- Create, retrieve, and delete personal goals.
- Organize tasks under individual goals.
- Track goal progress based on task completion.
- Sort goals by creation date, title, and progress.
- Dynamic pagination.

### Task Management

- Create, retrieve, update, and delete tasks.
- Assign priorities: High, Medium, and Low.
- Track task completion status.
- Mark individual tasks as complete or incomplete.
- Perform bulk completion operations.
- Sort tasks by creation date, due date, and priority.
- Dynamic pagination.

### Dashboard

- Retrieve an overview of personal goals and tasks.
- Track active and completed goals.
- Monitor task completion statistics.

### Authentication & Security

- Email and password authentication.
- Passwordless authentication using one-time email codes.
- JWT-based access tokens.
- Refresh token management and rotation.
- OAuth2 authentication through Google.
- Account linking and unlinking for external OAuth providers.
- Password reset and password change functionality.
- BCrypt password hashing.

### Additional Functionality

- Temporary authentication code storage using Redis.
- Email delivery using Spring Mail.
- HTML email templates using Thymeleaf.
- Request validation using Jakarta Validation.
- API documentation using SpringDoc OpenAPI.

---

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4 |
| Security | Spring Security, JWT, OAuth2 |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL |
| Temporary Storage | Redis |
| Email | Spring Mail, Thymeleaf |
| API Documentation | SpringDoc OpenAPI |
| Build Tool | Maven |
| Utilities | Lombok |

---

## Application Architecture

Tasker follows a layered architecture that separates HTTP request handling, business logic, and data persistence.

### Architectural Layers

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests, validates input, and returns responses. |
| Management Service | Coordinates application operations and business workflows. |
| Service | Handles domain-specific operations and persistence interactions. |
| Repository | Provides database access through Spring Data JPA. |
| DTO / Request | Defines API response and request structures. |
| Mapper | Converts between entities and DTOs. |

### Supporting Components

- **MySQL:** Stores application data, including accounts, goals, tasks, and authentication-related entities.
- **Redis:** Stores temporary authentication-related data.
- **Email Service:** Handles email delivery for authentication and password recovery.

---

## Database Design

Tasker uses MySQL as its relational database, with Spring Data JPA and Hibernate handling persistence.

### Core Entities

| Entity | Description |
|---|---|
| Account | Represents an application user and owns personal goals. |
| Goal | Represents a personal goal belonging to an account. |
| Task | Represents an individual task associated with a goal. |
| OAuthIdentity | Stores external authentication provider identities linked to an account. |
| RefreshToken | Stores hashed refresh tokens associated with an account. |
| PasswordResetToken | Stores hashed password reset tokens and their expiration status. |

### Entity Relationships

- **Account → Goal:** One account can have multiple goals. Each goal belongs to one account.
- **Goal → Task:** One goal can contain multiple tasks. Each task belongs to one goal.
- **Account → OAuthIdentity:** One account can link multiple external authentication identities.
- **Account → RefreshToken:** One account can have multiple refresh tokens.
- **Account → PasswordResetToken:** One account can have multiple password reset tokens.

Entity relationships are implemented using unidirectional `@ManyToOne` associations with lazy fetching.

---

## Authentication & Security

Tasker supports multiple authentication methods through Spring Security.

### Authentication Methods

**Email & Password**

Users authenticate using their email address and password. Passwords are hashed using BCrypt.

**Passwordless Authentication**

Users can request a one-time authentication code through email. Temporary codes are stored and validated using Redis.

**OAuth2 Authentication**

Google authentication is integrated through Spring Security OAuth2 Client. The application also supports linking and unlinking external provider identities.

### Token Management

The application uses JWT-based access tokens and refresh tokens.

- Access tokens are used to authenticate API requests.
- Refresh tokens are persisted as hashes.
- Refresh tokens support expiration, rotation, and revocation.
- JWT authentication is handled through a custom security filter.

### Password Recovery

Users can request a password reset through email. Password reset tokens are stored as hashes, have configurable expiration times, and can only be used once.

---

## Design Decisions

### Slice Instead of Page

Tasker uses Spring Data `Slice` for paginated goal and task retrieval.

Unlike `Page`, `Slice` does not require a total element count. This avoids the additional count query typically associated with `Page` when the application only needs to determine whether another slice of results exists.

### Unidirectional Entity Relationships

Entity relationships are implemented primarily as unidirectional associations.

This keeps entity navigation straightforward and avoids maintaining unnecessary bidirectional relationships.

### UUID Identifiers

Entities use UUIDs as primary keys, providing identifiers that do not depend on sequential database-generated values.

### DTO Separation

Request objects and response DTOs are separated from persistence entities.

This keeps API contracts independent of the internal database representation.

### Layered Service Organization

Application operations are separated into controllers, management services, domain services, and repositories.

This provides clear responsibilities without introducing unnecessary architectural complexity.

---

## Scope & Limitations

Tasker was developed as a backend engineering project focused on core Spring Boot concepts, application architecture, REST API development, authentication, database interactions, and business logic.

The project emphasizes implementing essential backend functionality through a straightforward and maintainable architecture, while intentionally keeping certain production-oriented practices and infrastructure outside its scope.

Its architecture can be extended with additional capabilities as the project evolves.

---

## Getting Started

### Prerequisites

- Java 25
- Maven
- MySQL
- Redis

### Clone the Repository

```bash
git clone https://github.com/Encond/Tasker_Backend.git
cd Tasker_Backend
```

### Configuration

Configure the application properties in `application.yaml` or provide the corresponding environment variables.

The application requires the following environment variables:

| Variable | Description |
|---|---|
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `MAIL_USERNAME` | Email account |
| `MAIL_PASSWORD` | Email application password |
| `OAUTH_CLIENT_ID` | Google OAuth2 client ID |
| `OAUTH_CLIENT_SECRET` | Google OAuth2 client secret |
| `ACCESS_TOKEN_SECRET` | JWT signing secret |
| `ACCESS_TOKEN_EXPIRATION` | Access token expiration |
| `REFRESH_TOKEN_EXPIRATION` | Refresh token expiration |
| `AUTH_CODE_EXPIRATION` | Authentication code expiration |
| `AUTH_CODE_KEY_PREFIX` | Redis authentication code key prefix |
| `OAUTH_EXCHANGE_CODE_TIMEOUT` | OAuth exchange code timeout |
| `OAUTH_EXCHANGE_CODE_KEY_PREFIX` | Redis OAuth exchange code key prefix |

Make sure MySQL and Redis are running before starting the application.

### Run the Application

Using Maven:

```bash
./mvnw spring-boot:run
```

Or build the application:

```bash
./mvnw clean package
```

---

## API Documentation

Tasker uses SpringDoc OpenAPI to generate interactive API documentation.

After starting the application, access:

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI specification:** `http://localhost:8080/v3/api-docs`

---

## Future Improvements

Potential areas for further development include expanding the application's capabilities, improving test coverage, introducing asynchronous processing, and strengthening application-wide error handling.
