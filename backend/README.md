# TaskPulse — Full-Stack Task Manager (Backend)

A full-stack daily task management system built with **Java 21**, **Spring Boot 3.4.3**, **Spring Security (Stateless JWT)**, **Spring Data JPA (Hibernate)**, **SQLite / MySQL 8.0**, and **Vanilla HTML5 / CSS3 / JavaScript**.

- **Backend Workspace (STS):** `C:\Users\pmema\Documents\OS3\task-manager-backend`
- **Frontend Workspace (Eclipse):** `C:\Users\pmema\eclipse-OS3\task-manager-frontend`

---

## Features

- **User Authentication & Data Isolation**: Register and sign in with BCrypt-hashed passwords and stateless HMAC-SHA256 JWT tokens. Every task is scoped to `user_id` to prevent unauthorized access (IDOR).
- **Starter Task Onboarding**: Registering a new account automatically provisions 4 realistic sample tasks so you can explore filtering, sorting, and overdue tracking immediately.
- **Full Task CRUD**: Create, view details, full update (`PUT`), quick status update (`PATCH`), and delete tasks with confirmation modal.
- **Search, Multi-Filter, Sorting & Pagination**:
  - Search by title (case-insensitive `LIKE`)
  - Filter by `status` (`todo`, `in_progress`, `done`) and `priority` (`low`, `medium`, `high`)
  - Sort by `created_at`, `due_date`, `priority` (logical severity `HIGH > MEDIUM > LOW`), or `title` (`asc`/`desc`)
  - Server-side pagination (`page`, `limit`)
- **Live Summary Metrics**: Dashboard counts for **Total**, **To Do**, **In Progress**, **Completed**, and **Overdue** tasks (`due_date < today AND status != 'DONE'`).
- **Validation & Centralized Error Handling**: Jakarta Bean Validation (`@NotBlank`, `@Size`, `@NotNull`) + `GlobalExceptionHandler` returning uniform `400`, `401`, `404`, and `500` JSON responses.
- **Persistent Database Storage**: Defaults to local file-based **SQLite** (`./data/taskpulse.db`) with zero setup, supports **MySQL 8.0** via environment variables, and uses in-memory **H2** for integration tests.

---

## Prerequisites

- **JDK 21** (or JDK 17+)
- **Spring Tool Suite (STS)** or Maven Wrapper (`mvnw.cmd` / `./mvnw` included)
- **Eclipse IDE** + **Node.js 18+** (to serve the frontend project on `http://localhost:3000`)
- **Optional:** MySQL 8.0 or Docker Desktop

---

## Setup & Run Instructions

### 1. Run Backend in Spring Tool Suite (STS) or CLI

**In STS:**
1. Open STS with workspace `C:\Users\pmema\Documents\OS3`.
2. Go to **File → Import → Maven → Existing Maven Projects**.
3. Select `C:\Users\pmema\Documents\OS3\task-manager-backend` and click **Finish**.
4. Right-click `TaskPulseApplication.java` → **Run As → Spring Boot App**.

**Or from Terminal:**
```powershell
cd C:\Users\pmema\Documents\OS3\task-manager-backend
.\mvnw.cmd spring-boot:run
```

Backend runs at **`http://localhost:8080`**.  
Health check: `GET http://localhost:8080/api/health` → `{"status":"ok","service":"taskpulse-backend"}`.

### 2. Run Frontend in Eclipse or CLI

**In Eclipse:**
1. Open Eclipse with workspace `C:\Users\pmema\eclipse-OS3`.
2. Go to **File → Import → General → Existing Projects into Workspace** and select `C:\Users\pmema\eclipse-OS3\task-manager-frontend`.

**Start the Frontend Server:**
```powershell
cd C:\Users\pmema\eclipse-OS3\task-manager-frontend
npm start
```
Frontend runs at **`http://localhost:3000`** and automatically communicates with the backend at `http://localhost:8080`.

### 3. Run Automated Tests

```powershell
cd C:\Users\pmema\Documents\OS3\task-manager-backend
.\mvnw.cmd test
```

### 4. Run with Docker Compose (Optional)

```powershell
cd C:\Users\pmema\Documents\OS3\task-manager-backend
docker compose up --build
```

---

## Environment Variables (Optional)

Copy `.env.example` to `.env` (never commit `.env` or passwords):

| Variable | Default | Description |
| --- | --- | --- |
| `PORT` | `8080` | Backend HTTP port |
| `SPRING_DATASOURCE_URL` | `jdbc:sqlite:./data/taskpulse.db` | JDBC URL (`jdbc:mysql://...` for MySQL 8.0) |
| `SPRING_DATASOURCE_USERNAME` | *(empty)* | Database username (for MySQL) |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | Database password (for MySQL) |
| `JWT_SECRET` | *(random 32-byte key if blank)* | HMAC-SHA256 signing secret |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000,...` | Allowed frontend origins |

---

## Database Schema & Migrations

SQL scripts are included in `db/`:
- `db/migrations/001_create_tasks.sql` — Initial `tasks` table & indexes
- `db/migrations/002_add_users_and_task_owner.sql` — `users` table & `user_id` foreign key
- `db/initdb.sql` — Full SQLite initialization script
- `db/mysql_schema.sql` — MySQL 8.0 schema
- `db/seed.sql` — Sample task records

---

## REST API Endpoints

### Health & Authentication
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Public | Server health check (`200`) |
| `POST` | `/api/auth/register` | Public | Register user, seed 4 sample tasks, return `{ token, user }` (`201`) |
| `POST` | `/api/auth/login` | Public | Authenticate user, return `{ token, user }` (`200`) or `401` |
| `GET` | `/api/auth/me` | Bearer JWT | Return current authenticated user (`200`) |

### Tasks (Requires `Authorization: Bearer <token>`)
| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/tasks` | List tasks with `status`, `priority`, `search`, `sortBy`, `sortOrder`, `page`, `limit`. Returns `{ tasks, pagination, summary }`. |
| `GET` | `/api/tasks/{id}` | Retrieve task details (`200`) or `404` if missing/not owned |
| `POST` | `/api/tasks` | Create a new task (`201`) |
| `PUT` | `/api/tasks/{id}` | Full task update (`200`) |
| `PATCH` | `/api/tasks/{id}` | Partial update (e.g., inline status change) (`200`) |
| `DELETE` | `/api/tasks/{id}` | Delete a task (`200`) |

---

## Architecture & Review Discussion Notes

1. **Frontend–Backend Communication**: The Eclipse frontend uses the browser `fetch` API to send JSON requests to `http://localhost:8080/api/**` with `Authorization: Bearer <jwt>` headers. Spring Security handles CORS preflight (`OPTIONS`) and validates tokens in `JwtAuthFilter`.
2. **Storage & Validation**: Data persists in SQLite (`./data/taskpulse.db`) or MySQL 8.0 via Spring Data JPA. Requests are validated client-side before submit and server-side with Jakarta Validation (`@Valid`) and strict enum `@JsonCreator` parsing.
3. **Error Handling & Testing**: `GlobalExceptionHandler` (`@RestControllerAdvice`) normalizes `400`, `401`, `404`, and `500` errors into `{"error": {"message", "details"}}`. Automated `MockMvc` integration tests verify auth, CRUD, IDOR isolation, filtering, priority sorting, pagination, and validation against H2.
4. **Challenge Solved**: Sorting `@Enumerated(EnumType.STRING)` priorities (`LOW`, `MEDIUM`, `HIGH`) alphabetically put `HIGH` before `LOW` incorrectly; resolved using a Criteria API `CASE` expression in `TaskService` mapping `LOW=1, MEDIUM=2, HIGH=3` so priority sorting reflects true urgency.
5. **Future Improvements**: Move JWT storage to `HttpOnly; Secure; SameSite=Lax` cookies, adopt Flyway for versioned SQL migrations, and add drag-and-drop Kanban board view.
