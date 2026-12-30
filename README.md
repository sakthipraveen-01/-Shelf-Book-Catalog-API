# Shelf – Book Discovery & Catalog API

## 1. Overview

**Shelf** is a RESTful Book Discovery and Catalog Management System built with **Java 21** and **Spring Boot**. It provides clean, paginated, and documented endpoints for creating, browsing, searching, filtering, updating, and deleting book catalog records backed by **MySQL** and **Flyway** database migrations.

---

## 2. Problem Statement

Libraries, bookstores, and digital reading platforms need a reliable, structured backend service to manage book inventories and allow users to discover titles by keyword, category, ISBN, or availability without exposing internal database models or sacrificing data integrity.

---

## 3. Main Features

- **Full Book CRUD**: Create, read, update, and delete book catalog entries.
- **Discovery & Search**: Case-insensitive keyword search across title, author, ISBN, and description.
- **Filtering**: Filter books by category (case-insensitive) or availability status (`true` / `false`).
- **ISBN Lookup & Uniqueness**: Fast lookup by unique ISBN with conflict detection (`409 Conflict`).
- **Pagination & Sorting**: Server-side pagination and sorting on all collection endpoints (`page`, `size`, `sortBy`, `direction`).
- **DTO & Mapper Separation**: Request/Response DTOs with Bean Validation (`jakarta.validation`) and dedicated mapping.
- **Centralized Exception Handling**: Consistent JSON error responses via `@RestControllerAdvice`.
- **Database Migrations**: Versioned schema management with Flyway and Hibernate `ddl-auto=validate`.
- **Interactive API Docs**: OpenAPI 3 / Swagger UI documentation.

---

## 4. Technology Stack

- **Language**: Java 21
- **Framework**: Spring Boot 4.2.1 (Spring Web MVC, Spring Data JPA, Bean Validation)
- **ORM**: Hibernate
- **Database**: MySQL 8 (H2 in MySQL mode for isolated unit/context tests)
- **Migrations**: Flyway (`spring-boot-starter-flyway` + `flyway-mysql`)
- **API Documentation**: Springdoc OpenAPI / Swagger UI (`3.0.1`)
- **Testing**: JUnit 5, Mockito, MockMvc
- **Build Tool**: Maven (with Maven Wrapper `mvnw` / `mvnw.cmd`)

---

## 5. Project Architecture

The project follows a clean layered architecture under `com.shelf`:

```text
com.shelf
├── ShelfApplication.java        # Application entry point
├── config                       # OpenAPI / Swagger configuration
├── controller                   # REST controllers (HTTP layer only)
├── dto
│   ├── request                  # Validated request payloads
│   └── response                 # Standardized API, paged, and error responses
├── entity                       # JPA entities mapped to database tables
├── enums                        # Domain/sorting enums
├── exception                    # Custom exceptions and @RestControllerAdvice
├── mapper                       # Entity <-> DTO conversion
├── repository                   # Spring Data JPA repositories & JPQL queries
├── service                      # Service interfaces (business contracts)
└── service.impl                 # Service implementations (business rules)
```

---

## 6. Database Setup Instructions

1. Ensure **MySQL 8** is installed and running on `localhost:3306`.
2. By default, `spring.datasource.url` includes `createDatabaseIfNotExist=true`, so `shelf_db` is created automatically on startup if the MySQL user has privileges. Alternatively, create it manually:
   ```sql
   CREATE DATABASE IF NOT EXISTS shelf_db;
   ```
3. Flyway automatically runs `src/main/resources/db/migration/V1__create_books_table.sql` on startup.
4. *(Optional - Development Sample Data)*: To seed sample books across **Technology, Programming, Science, Fiction, Education, and Business**, run the application with the `dev` profile (`--spring.profiles.active=dev`), which loads `src/main/resources/db/dev/V2__seed_sample_books.sql`.

---

## 7. Environment Variable Configuration

Database credentials are never hardcoded. Configure the following environment variables before running the application:

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:mysql://localhost:3306/shelf_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *.....* |

**PowerShell example:**
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="*****"
```

**Bash / macOS / Linux example:**
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
```

---

## 8. How to Run the Project

### Using Maven Wrapper

```bash
# Run with production migrations only
./mvnw spring-boot:run

# Run with development sample data seeded via Flyway
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows PowerShell:
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The server starts on `http://localhost:8080`.

---

## 9. API Endpoint Documentation

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/books` | Create a new book |
| `GET` | `/api/books?page=0&size=10&sortBy=title&direction=asc` | Get all books (paginated & sorted) |
| `GET` | `/api/books/{id}` | Get a book by ID |
| `PUT` | `/api/books/{id}` | Update an existing book |
| `DELETE` | `/api/books/{id}` | Delete a book by ID |
| `GET` | `/api/books/search?keyword=spring` | Search by title, author, ISBN, or description |
| `GET` | `/api/books/category/{category}` | Filter books by category |
| `GET` | `/api/books/available?available=true` | Filter books by availability |
| `GET` | `/api/books/isbn/{isbn}` | Get a book by unique ISBN |

---

## 10. Swagger URL

Once the application is running, open Swagger UI in your browser:

- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

---

## 11. Sample API Requests

### Create a Book (`POST /api/books`)

```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Spring Boot Fundamentals",
    "author": "Jane Doe",
    "isbn": "9781234567890",
    "category": "Technology",
    "description": "A practical guide to Spring Boot microservices.",
    "price": 39.99,
    "publishedDate": "2024-05-10",
    "available": true
  }'
```

### Get Paginated Books (`GET /api/books`)

```bash
curl "http://localhost:8080/api/books?page=0&size=10&sortBy=title&direction=asc"
```

### Search Books (`GET /api/books/search`)

```bash
curl "http://localhost:8080/api/books/search?keyword=spring"
```

### Filter by Category (`GET /api/books/category/{category}`)

```bash
curl "http://localhost:8080/api/books/category/Programming"
```

### Filter by Availability (`GET /api/books/available`)

```bash
curl "http://localhost:8080/api/books/available?available=true"
```

### Get Book by ISBN (`GET /api/books/isbn/{isbn}`)

```bash
curl "http://localhost:8080/api/books/isbn/9781617292545"
```

---

## 12. Testing Instructions

Unit and controller tests use **JUnit 5**, **Mockito**, **MockMvc**, and an isolated **H2** in-memory database (never connecting to a production database).

Run all tests:
```bash
./mvnw test
```
On Windows PowerShell:
```powershell
.\mvnw.cmd test
```

---

## 13. Future Enhancements

- Add Spring Security with JWT authentication and role-based access control (`ADMIN`, `USER`).
- Add book cover image upload/URL support and publisher metadata.
- Add borrowing/reservation workflows with due-date tracking.
- Add Redis caching for popular search and category queries.
- Add Docker and `docker-compose.yml` for one-command MySQL + API deployment.
