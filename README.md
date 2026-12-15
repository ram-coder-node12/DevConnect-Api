# DevConnect API — Lab 01 (Group A)

REST API for the **DevConnect** platform built with Spring Boot and Spring Data JPA, completing both the **Developer** and **Project** modules using DTO contracts at the controller boundary, service-layer entity mapping, and JPA/JPQL repository queries.

---

## Group & Starter Information

- **Group:** Group A
- **Starter Repository:** `github.com/ayushsharmasst/DevConnect-2`
- **Packages Retained:** `com.devconnect.DevConnect.{config, controller, dto, exception, mapper, model, repository, service}`

---

## Prerequisites & Local Database Setup

1. **Install Java 17+** (and set `JAVA_HOME`) and **PostgreSQL**.
2. Create the local database and user in PostgreSQL:
   ```sql
   CREATE DATABASE devconnecta;
   CREATE USER devconnect_a WITH PASSWORD 'your_local_password';
   GRANT ALL PRIVILEGES ON DATABASE devconnecta TO devconnect_a;
   ```
3. Provide credentials **without committing them** using either:
   - Environment variables:
     ```powershell
     $env:DB_URL="jdbc:postgresql://localhost:5432/devconnecta"
     $env:DB_USERNAME="devconnect_a"
     $env:DB_PASSWORD="your_local_password"
     ```
   - Or an untracked `src/main/resources/application-local.properties` file (already listed in `.gitignore`):
     ```properties
     spring.datasource.url=jdbc:postgresql://localhost:5432/devconnecta
     spring.datasource.username=devconnect_a
     spring.datasource.password=your_local_password
     ```
4. Start the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   On first startup, `SkillDataInitializer` seeds starter skills (`1: Java`, `2: Spring Boot`, `3: PostgreSQL`, `4: React`, `5: TypeScript`, `6: Docker`, `7: Python`, `8: Node.js`) when the `skills` table is empty.

---

## Endpoint List

### Health & Status
| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/health` | Basic health check string |
| `GET` | `/api/v1/status` | Application status payload |

### Developer Module (`/api/v1/developers`)
| Method | Path | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Retrieve a developer by ID | `200 OK` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement update of a developer | `200 OK` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer | `200 OK` |
| `GET` | `/api/v1/developers/search?skill={name}` | Search developers by skill name (case-insensitive) | `200 OK` |

### Project Module (`/api/v1/projects`)
| Method | Path | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project | `201 Created` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Retrieve a project by ID | `200 OK` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement update of a project | `200 OK` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `200 OK` |
| `GET` | `/api/v1/projects/search?skill={name}` | Search projects by tech stack skill (case-insensitive) | `200 OK` |
| `GET` | `/api/v1/projects/developers/{id}` | List projects owned by or joined by a developer | `200 OK` |

### Error Status Conventions
- `404 Not Found`: Target resource ID (`developerId`, `projectId`), related `ownerId`, member `developerId`, or requested `skillIds` do not exist.
- `409 Conflict`: Duplicate developer `email` or `phoneNumber`, duplicate `projectTitle` for the same owner, or duplicate `developerId` entries in a project's `members` list.
- `400 Bad Request`: Validation failures, blank `skill` search query, or explicit `null` sent for non-nullable fields in `PATCH`.
- Empty search/list results (when the query or parent developer exists) return `200 OK` with `[]`.

---

## Request & Response DTO Field Descriptions

Server-controlled fields (`id`, `createdAt`, `updatedAt`, `joinedAt`) are never accepted in request DTOs and are preserved across updates.

### Developer DTOs
- **`CreateDeveloperRequestDTO`** (`POST`) & **`UpdateDeveloperRequestDTO`** (`PUT`):
  - `name` (`String`, required, 2–100 chars)
  - `email` (`String`, required, unique, valid email)
  - `phoneNumber` (`String`, required, unique, E.164 format e.g. `+919876543210`)
  - `bio` (`String`, required, max 2000 chars)
  - `githubUrl` (`String`, optional URL)
  - `linkedInUrl` (`String`, optional URL)
  - `yearsOfExperience` (`Double`, required, `0`–`60`)
  - `skillIds` (`List<Long>`, optional — resolved via `SkillRepository`)
- **`PatchDeveloperRequestDTO`** (`PATCH`):
  - Same mutable fields, all optional.
  - **Omitted fields:** remain unchanged.
  - **Explicit `null` on nullable optional fields (`githubUrl`, `linkedInUrl`, `yearsOfExperience`):** clears the field to `null`.
  - **Explicit `null` (or blank) on required non-nullable fields (`name`, `email`, `phoneNumber`, `bio`):** rejected with `400 Bad Request`.
  - **`skillIds`:** omitted stays unchanged; `[]` or explicit `null` clears skills.
- **`DeveloperResponseDTO`**:
  - `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>` sorted skill names), `activeProjectCount` (`int`), `createdAt`, `updatedAt`.

### Project DTOs
- **`CreateProjectRequestDTO`** (`POST`) & **`UpdateProjectRequestDTO`** (`PUT`):
  - `projectTitle` (`String`, required, 2–150 chars, unique per owner)
  - `description` (`String`, required, max 2000 chars)
  - `ownerId` (`Long`, required — resolved via `DeveloperRepository`)
  - `githubUrl` (`String`, optional URL)
  - `techStackIds` (`List<Long>`, optional — resolved via `SkillRepository`)
  - `members` (`List<ProjectMemberRequestDTO>`, optional — each item has `developerId` (`Long`) and `role` (`OWNER | ADMIN | MENTOR | CONTRIBUTOR`))
- **`PatchProjectRequestDTO`** (`PATCH`):
  - Same mutable fields, all optional.
  - **Omitted fields:** remain unchanged.
  - **Explicit `null` on nullable optional field (`githubUrl`):** clears to `null`.
  - **Explicit `null` (or blank) on required fields (`projectTitle`, `description`, `ownerId`):** rejected with `400 Bad Request`.
  - **`techStackIds` / `members`:** omitted stays unchanged; `[]` or explicit `null` clears the list.
- **`ProjectResponseDTO`**:
  - `id`, `projectTitle`, `description`, `githubUrl`, `owner` (`DeveloperSummaryDTO`: `{ id, name, email, githubUrl }`), `techStack` (`List<String>` sorted skill names), `members` (`List<ProjectMemberSummaryDTO>`: `{ developerId, developerName, role, joinedAt }`), `createdAt`.

---

## Postman Collection & Verification Checklist

Import [`DevConnect-Lab01.postman_collection.json`](./DevConnect-Lab01.postman_collection.json) into Postman (`baseUrl` = `http://localhost:8080`) and run the checks in order:
1. Create Developer 1 (`POST /api/v1/developers`) with `skillIds: [1, 2]` -> `201 Created`.
2. Create Developer 2 (`POST /api/v1/developers`) with `skillIds: [3, 4]` -> `201 Created`.
3. Duplicate Developer email/phone check (`POST /api/v1/developers`) -> `409 Conflict`.
4. List Developers (`GET /api/v1/developers`) and Get by ID (`GET /api/v1/developers/1`) -> `200 OK`.
5. Unknown Developer ID (`GET /api/v1/developers/9999`) -> `404 Not Found`.
6. Full update Developer (`PUT /api/v1/developers/1`) -> `200 OK`.
7. Partial update Developer (`PATCH /api/v1/developers/1`, changing only `bio`) -> `200 OK`, untouched fields remain unchanged.
8. Skill search matching (`GET /api/v1/developers/search?skill=java`) -> returns Developer 1; nonmatching (`?skill=rust`) -> `200 OK` with `[]`.
9. Create Project (`POST /api/v1/projects`) with `ownerId: 1`, `techStackIds: [1, 2, 3]`, and `members` -> `201 Created`.
10. Duplicate Project title for same owner (`POST /api/v1/projects`) -> `409 Conflict`.
11. Unknown `ownerId` (`POST /api/v1/projects`) -> `404 Not Found`.
12. List Projects, Get Project by ID, Unknown Project ID (`404`), PUT Project, PATCH Project (confirm untouched fields stay unchanged).
13. Search Projects by matching skill (`?skill=postgresql`) and nonmatching skill (`?skill=cobol`).
14. Get Projects by Developer ID (`GET /api/v1/projects/developers/1` and `GET /api/v1/projects/developers/2` for member lookup, plus `9999` -> `404 Not Found`).
15. Restart the application and re-run `GET /api/v1/developers` and `GET /api/v1/projects` to confirm PostgreSQL persistence.

### Build & Runtime Verification Status
- **Compilation & Unit Context Test:** `.\mvnw.cmd test` passed (`DevConnectApplicationTests`: 1/1 passed, `BUILD SUCCESS`) on JDK 17 (`Temurin-17.0.21+2`) connected to local PostgreSQL (`devconnecta`).
- **End-to-End API & Persistence Checks Passed:**
  - `GET /health` -> `200 OK`
  - Developer `POST` (`201`), duplicate email `POST` (`409`), `GET` list & by ID (`200`), unknown ID (`404`), `PUT` full update preserving `id`/`createdAt` (`200`), `PATCH` partial update keeping untouched fields & clearing explicit `null` on `githubUrl` (`200`), `PATCH` with explicit `null` on required `name` (`400`), skill search matching (`java`) & nonmatching (`cobol` -> `[]`).
  - Project `POST` (`201`) with bounded `owner`, `techStack`, and `members`, duplicate title for same owner (`409`), unknown `ownerId` (`404`), `GET` list & by ID (`200`), unknown ID (`404`), `PUT` full update (`200`), `PATCH` partial update keeping untouched fields (`200`), skill search matching (`postgresql`) & nonmatching (`cobol` -> `[]`), projects by developer ID for owner & member (`200`) and unknown developer ID (`404`).
  - **Restart persistence:** Stopped and restarted the packaged Spring Boot JAR and verified both Developer and Project updates persisted in PostgreSQL.
