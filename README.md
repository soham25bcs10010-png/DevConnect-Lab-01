# DevConnect API - Lab 01

Completed Group A starter for the Spring Boot lab. The API uses request/response DTOs at its HTTP boundary, keeps entity mapping and persistence in the service layer, and uses Spring Data JPA for persistence and skill searches.

## Requirements

- Java 17
- PostgreSQL 14 or later
- Maven (or the included Maven Wrapper)

## Database and run

Create a local database and user, for example:

```sql
CREATE USER devconnect WITH PASSWORD 'choose-a-local-password';
CREATE DATABASE devconnect OWNER devconnect;
```

Set these environment variables before launching. The URL and username have local defaults; password is intentionally read from the environment.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/devconnect'
$env:DB_USERNAME = 'devconnect'
$env:DB_PASSWORD = 'your-local-password'
.\mvnw.cmd spring-boot:run
```

The development schema is managed with Hibernate `update`. Never put database credentials in source control. The application listens on `http://localhost:8080`.

## API routes

All routes use `/api/v1` and JSON. Missing resources return 404, invalid request fields return 400, duplicate email/phone or constraint conflicts return 409. List routes return an empty JSON array when there are no matches.

| Method | Route | Purpose |
| --- | --- | --- |
| POST | `/developers` | Create developer |
| GET | `/developers` | List developers |
| GET | `/developers/{id}` | Get developer |
| PUT | `/developers/{id}` | Replace editable developer fields |
| PATCH | `/developers/{id}` | Update only supplied fields |
| GET | `/developers/search?skill=Java` | Find developers by skill, case-insensitive |
| POST | `/projects` | Create project (owner supplied by ID) |
| GET | `/projects` | List projects |
| GET | `/projects/{id}` | Get project |
| PUT | `/projects/{id}` | Replace editable project fields |
| PATCH | `/projects/{id}` | Update only supplied fields |
| GET | `/projects/search?skill=Java` | Find projects by tech-stack skill |
| GET | `/projects/developers/{id}` | List projects owned by a developer |

## DTO contracts

Developer create and PUT bodies use `name`, `email`, `phoneNumber` (E.164), `bio`, `yearsOfExperience` (0-60), optional `githubUrl`, optional `linkedInUrl`, and `skills` (an array of skill names). The response uses an `id`, those public profile fields, skill names, `activeProjectCount`, and server-managed creation/update timestamps. It excludes phone number and entity relationships.

Project create and PUT bodies use `projectTitle`, `description`, `ownerId`, `techStack` (array of skill names), and optional `githubUrl`. Responses include `id`, project details, `ownerId`, `ownerName`, stack names, and server-managed `createdAt`; they do not include nested entities.

PUT requires a complete request body and replaces all editable fields. PATCH updates only keys that are present. For PATCH, explicit `null` clears optional URLs; explicit `null` for required values is rejected. Setting `skills` or `techStack` to `null` or `[]` clears the corresponding list. IDs and timestamps are never writable from the API.

## Database queries

This lab does not require a standalone SQL script. Persistence uses Spring Data JPA: derived repository methods handle email, phone, and skill lookups; parameterized JPQL handles developer/project skill searches and projects by owner. The JPQL uses entity/property names and DISTINCT to prevent duplicate results from collection joins. Hibernate manages the PostgreSQL schema from the entity mappings in development mode.

## Verification status

- The Maven package build completed successfully with tests skipped.
- The included Postman collection covers Developer and Project CRUD, PATCH, skill searches, projects by owner, 404 and duplicate-conflict cases, and restart-persistence checks.
- Live Postman requests and restart persistence against PostgreSQL have not been run here because a PostgreSQL server is unavailable. Run the collection against a local PostgreSQL database before treating those checks as verified.
- The Maven test process started with H2 but stalled during Mockito self-attachment on Java 24. No passing test result is claimed.

Use disposable records when repeatedly running the Postman collection, because successful creates are persisted.
