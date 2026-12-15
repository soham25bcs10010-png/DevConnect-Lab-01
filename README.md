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

## Verification

Import `postman/DevConnect-Lab01.postman_collection.json` into Postman. Set the `baseUrl` collection variable if the server is not running on localhost. Run the requests in order: create developer, search/get/update developer, create project, get/search/list projects by owner, update the project, then repeat selected GETs after restarting the application to confirm database persistence. The create request generates a fresh email and phone each run. A nonexistent ID should return 404; creating the same email should return 409; PATCH checks include retaining fields that were omitted.

The collection is an executable request checklist. Use a local database with disposable records when running it repeatedly, since created records are persisted.

`mvn test` runs the starter context-load check against an isolated in-memory H2 database. Application runs still use PostgreSQL from the environment settings above.
