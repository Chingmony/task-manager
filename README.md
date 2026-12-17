# Task Management API

A small Spring Boot REST API for managing tasks. Built to learn layered architecture, Spring Data JPA, validation and testing.

**Stack:** Java 21 · Spring Boot 3.5 · Maven · H2 (in-memory) · Spring Data JPA · Bean Validation · JUnit 5 + Mockito · springdoc OpenAPI

## Architecture

```
Controller  →  Service (interface + impl)  →  Repository  →  H2
  (DTOs)         (DTO ⇄ Entity mapping)        (Entities)
```

| Package | Responsibility |
|---|---|
| `controller` | HTTP mapping, `@Valid` input, status codes |
| `service` | Business logic, transactions, entity↔DTO mapping |
| `repository` | Spring Data JPA interface (no implementation to write) |
| `entity` | `Task`, `TaskStatus`, `TaskPriority` (JPA mapping) |
| `dto` | `TaskRequest` (input + validation), `TaskResponse` (output) |
| `exception` | `ResourceNotFoundException`, `GlobalExceptionHandler`, `ErrorResponse` |
| `config` | OpenAPI metadata |

## Prerequisites
JDK 21 and Maven 3.9+ (`java -version`, `mvn -v`). Docker is optional.

## Build, test, run
```bash
mvn clean package            # compiles, runs all 29 tests, builds target/task-manager-0.0.1-SNAPSHOT.jar
mvn test                     # tests only
mvn spring-boot:run          # run without building the JAR
java -jar target/task-manager-0.0.1-SNAPSHOT.jar
```
The app listens on **http://localhost:8080**. If that port is busy, add `--server.port=8081`.

| URL | What |
|---|---|
| `/swagger-ui.html` | Interactive API docs |
| `/v3/api-docs` | OpenAPI JSON |
| `/h2-console` | DB console. JDBC URL `jdbc:h2:mem:taskdb`, user `sa`, empty password |

## Docker
The Dockerfile packages the already-built JAR, so build it first.
```bash
mvn clean package
docker build -t task-manager:1.0 .
docker run --rm -p 8080:8080 --name task-manager task-manager:1.0
# if 8080 is busy on your machine: docker run --rm -p 8081:8080 task-manager:1.0
```

## API

| Method | Endpoint | Success | Errors |
|---|---|---|---|
| POST | `/api/tasks` | 201 | 400 |
| GET | `/api/tasks` | 200 | |
| GET | `/api/tasks/{id}` | 200 | 400 (bad id), 404 |
| PUT | `/api/tasks/{id}` | 200 | 400, 404 |
| DELETE | `/api/tasks/{id}` | 204 | 404 |
| GET | `/api/tasks/status/{status}` | 200 | 400 (bad status) |
| GET | `/api/tasks/search?title=kw` | 200 | 400 (missing param) |

Validation: `title` required, max 100 chars · `description` max 500 · `status` (`TODO`, `IN_PROGRESS`, `COMPLETED`) and `priority` (`LOW`, `MEDIUM`, `HIGH`) required.
`PUT` is a full replacement, so send all fields.

## Examples (curl)
Use `localhost:8081` if you changed the port. In Windows PowerShell use `curl.exe`, and put JSON in a single-quoted string with the quotes escaped, or use Postman or Swagger UI.

**Create** `201`
```bash
curl -X POST http://localhost:8080/api/tasks -H "Content-Type: application/json" \
  -d '{"title":"Learn Spring Boot","description":"Finish the tutorial","status":"TODO","priority":"HIGH"}'
```
```json
{"id":1,"title":"Learn Spring Boot","description":"Finish the tutorial","status":"TODO","priority":"HIGH","createdAt":"2026-12-17T11:53:44.408088","updatedAt":"2026-12-17T11:53:44.408088"}
```

**Get all / by id**: `curl http://localhost:8080/api/tasks` · `curl http://localhost:8080/api/tasks/1`

**Update** `200`
```bash
curl -X PUT http://localhost:8080/api/tasks/1 -H "Content-Type: application/json" \
  -d '{"title":"Learn Spring Boot","description":"Done!","status":"COMPLETED","priority":"HIGH"}'
```

**Filter by status**: `curl http://localhost:8080/api/tasks/status/IN_PROGRESS`

**Search by title** (case-insensitive, partial): `curl "http://localhost:8080/api/tasks/search?title=test"`

**Delete** `204`: `curl -X DELETE http://localhost:8080/api/tasks/1`

**Not found** `404`
```json
{"timestamp":"2026-12-17T11:53:46.3688138","status":404,"error":"Not Found","message":"Task not found with id 99"}
```

**Validation error** `400` (body `{"title":"","status":"TODO"}`)
```json
{"timestamp":"2026-12-17T11:53:46.7030156","status":400,"error":"Bad Request","message":"Validation failed","fieldErrors":{"priority":"priority is required (LOW, MEDIUM, HIGH)","title":"title must not be blank"}}
```

**Invalid enum** `400` (body with `"status":"DONE"`)
```json
{"timestamp":"2026-12-17T11:53:47.1384067","status":400,"error":"Bad Request","message":"Malformed JSON request or invalid enum value"}
```

## Tests
| Class | Type | Covers |
|---|---|---|
| `TaskServiceImplTest` | Unit (Mockito, no Spring) | create, get, not found, update, delete, filter, search |
| `TaskControllerTest` | `@WebMvcTest` + MockMvc | status codes, validation errors, 404s, bad input |
| `TaskRepositoryTest` | `@DataJpaTest` (real H2) | save/timestamps, derived queries, delete |

## Notes
- Data is in memory and disappears when the app stops (`ddl-auto=create-drop`).
- The H2 console is for development only. Disable it and switch to a real database plus migrations for production.
