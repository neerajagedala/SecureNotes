# Secure Notes App — Backend

A secure REST API built with Spring Boot that allows users to create, update, delete, and view their own notes, while admins have full access to all users and their notes.

Built as a learning project to understand real-world Spring Boot backend development: layered architecture, JWT authentication, and role-based access control (RBAC).

---

## Tech Stack

- **Java 17**
- **Spring Boot 4.1.0**
- **Spring Data JPA** (Hibernate)
- **Spring Security** + **JWT** (`jjwt` 0.12.6)
- **MySQL**
- **Lombok**
- **Bean Validation** (Jakarta Validation)
- **springdoc-openapi** (Swagger UI)
- **Maven**

---

## Architecture

The project follows a standard layered architecture:

```
com.notesapp.secure_notes_app
├── entity          → JPA entities (Note, User, Role)
├── repository      → Spring Data JPA interfaces
├── dto             → Request/Response DTOs
├── service         → Service interfaces
├── serviceimpl     → Service implementations
├── controller      → REST controllers
├── exception       → Custom exceptions + global exception handler
└── config          → Security config, JWT utilities, OpenAPI config
```

**Flow:** `Controller → Service (interface) → ServiceImpl → Repository → Database`

Entities are never exposed directly through the API — all data in/out passes through DTOs.

---

## Features

- User registration with hashed passwords (BCrypt)
- JWT-based stateless authentication (login → token → protected requests)
- Role-based access control: `USER` and `ADMIN`
- Ownership enforcement — users can only access their own notes
- Admins can view/manage all users' notes and bypass ownership checks
- Centralized exception handling with consistent JSON error responses
- Request validation with clear field-level error messages
- Interactive API docs via Swagger UI

---

## Getting Started

### Prerequisites

- Java 17+
- Maven (or use your IDE's bundled Maven)
- MySQL Server running locally

### 1. Create the database

```sql
CREATE DATABASE secure_notes_db;
```

### 2. Configure `application.properties`

```properties
spring.application.name=secure-notes-app

spring.datasource.url=jdbc:mysql://localhost:3306/secure_notes_db
spring.datasource.username=root
spring.datasource.password=your_mysql_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

jwt.secret=ThisIsASecretKeyForJWTSigningPleaseChangeInProductionAndKeepItSafe123456
jwt.expiration=86400000
```

> **Note:** In production, `jwt.secret` and DB credentials should come from environment variables, not be committed to source control. `ddl-auto=update` is used here for learning convenience — production apps typically use `validate`/`none` with a migration tool like Flyway or Liquibase.

### 3. Run the application

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

### 4. Explore the API

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **Postman collection:** see `secure-notes-app.postman_collection.json` in this repo

---

## Authentication Flow

1. `POST /api/users/register` — create an account (always registers as role `USER`)
2. `POST /api/auth/login` — authenticate and receive a JWT
3. Include the token on all subsequent requests:
   ```
   Authorization: Bearer <token>
   ```
4. Token expires after 24 hours (configurable via `jwt.expiration`)

To test admin functionality, manually promote a user in the database:
```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```
Then log in again — the JWT is issued at login time and won't reflect a role change until you get a fresh token.

---

## API Overview

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/users/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Log in, receive JWT |
| GET | `/api/users` | Admin only | List all users |
| GET | `/api/users/{id}` | Admin only | Get a user by ID |
| DELETE | `/api/users/{id}` | Admin only | Delete a user |
| POST | `/api/notes` | Authenticated | Create a note (owned by current user) |
| GET | `/api/notes` | Authenticated | Get current user's notes |
| GET | `/api/notes/{noteId}` | Authenticated | Get a note (own note, or any note if admin) |
| PUT | `/api/notes/{noteId}` | Authenticated | Update a note (own note, or any note if admin) |
| DELETE | `/api/notes/{noteId}` | Authenticated | Delete a note (own note, or any note if admin) |
| GET | `/api/notes/all` | Admin only | Get every note across all users |

Full request/response schemas are available in Swagger UI.

---

## Error Response Format

All errors return a consistent shape:

```json
{
  "timestamp": "2026-07-16T16:53:19.31",
  "status": 404,
  "error": "Not Found",
  "message": "Note not found with id: 5",
  "path": "/api/notes/5"
}
```

Validation errors return a field-level map instead:

```json
{
  "title": "Title is required",
  "content": "Content is required"
}
```

| Status | Meaning |
|--------|---------|
| 400 | Validation failure |
| 401 | Not authenticated (missing/invalid/expired token) |
| 403 | Authenticated, but not authorized (wrong role, or not the note's owner) |
| 404 | Resource not found |
| 409 | Conflict (duplicate username/email) |
| 500 | Unexpected server error |

---

## Security Notes

- Passwords are hashed with BCrypt before storage — never stored in plain text
- JWT payload is signed (integrity-protected) but not encrypted — never put sensitive data in token claims
- The API is fully stateless — no server-side sessions; every request is authenticated independently via its token
- Notes are scoped to the authenticated user via the JWT identity, not via any client-supplied ID

---

## Roadmap

- [x] Phase 1 — Core CRUD (no security)
- [x] Phase 2 — User ↔ Note relationship, manual ownership testing
- [x] Phase 3 — Spring Security, JWT, RBAC, ownership enforcement
- [ ] Frontend (in progress)
