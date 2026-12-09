# TaskPulse — Full-Stack Task Manager (Assignment 1)

A full-stack daily task management web application built with **Java 21**, **Spring Boot 3.4.3**, **Spring Security (Stateless JWT)**, **Spring Data JPA (Hibernate)**, **SQLite / MySQL 8.0**, and **Vanilla HTML5 / CSS3 / JavaScript**.

---

## Table of Contents

1. [Features](#features)
2. [Tech Stack](#tech-stack)
3. [Project Structure](#project-structure)
4. [Prerequisites](#prerequisites)
5. [Setup & Run Instructions](#setup--run-instructions)
6. [Environment Configuration](#environment-configuration)
7. [Database Schema & Sample Data](#database-schema--sample-data)
8. [REST API Reference](#rest-api-reference)
9. [Running Tests](#running-tests)
10. [Docker Setup](#docker-setup)
11. [Screenshots](#screenshots)
12. [Review Discussion Notes](#review-discussion-notes)

---

## Features

- **User Authentication & Data Isolation**: Register a new account (which redirects to Sign In), authenticate with BCrypt-hashed passwords, and receive a stateless HMAC-SHA256 JWT token. Every task is scoped by `user_id` so users only access their own tasks.
- **Starter Onboarding Tasks**: New accounts receive 4 realistic starter tasks automatically to demonstrate status tracking, priorities, and overdue detection.
- **Full Task CRUD**: Create, view details, full edit (`PUT`), inline quick status update (`PATCH`), and delete tasks with a confirmation modal.
- **Search, Filter, Sort & Pagination**:
  - Real-time debounced search by title
  - Filter by `status` (`todo`, `in_progress`, `done`) and `priority` (`low`, `medium`, `high`)
  - Sort by `created_at`, `due_date`, `priority` (ordered by true severity `LOW < MEDIUM < HIGH`), or `title` (`asc` / `desc`)
  - Server-side pagination (`page`, `limit`)
- **Live Summary Dashboard**: Clickable metric cards for **Total**, **To Do**, **In Progress**, **Completed**, and **Overdue** tasks.
- **Validation & Clear UI Feedback**: Client-side and server-side Jakarta Bean Validation (`@Valid`), uniform JSON error responses (`400`, `401`, `404`, `500`), loading spinner, empty state, error-with-retry state, and toast notifications.
- **Responsive Design**: Works across desktop and mobile screen widths.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Language** | Java 21 |
| **Backend** | Spring Boot 3.4.3 (Web, Security, Data JPA / Hibernate, Validation) |
| **Authentication** | Stateless HMAC-SHA256 JWT + `BCryptPasswordEncoder` |
| **Frontend** | Vanilla HTML5, CSS3, ES6+ JavaScript (`fetch` API) |
| **Database** | SQLite (default persistent local DB), MySQL 8.0 (configurable), H2 (automated tests) |
| **Testing** | JUnit 5, Spring Boot Test, `MockMvc` |
| **Containers** | Multi-stage Docker & Docker Compose |

---

## Project Structure

```text
OS3-Assignment_Submission/
├── backend/
│   ├── db/
│   │   ├── migrations/
│   │   │   ├── 001_create_tasks.sql
│   │   │   └── 002_add_users_and_task_owner.sql
│   │   ├── initdb.sql
│   │   ├── mysql_schema.sql
│   │   └── seed.sql
│   ├── src/
│   │   ├── main/java/com/taskpulse/
│   │   │   ├── TaskPulseApplication.java
│   │   │   ├── config/DataInitializer.java
│   │   │   ├── controller/ (AuthController, TaskController, HealthController)
│   │   │   ├── dto/ (AuthResponse, LoginRequest, RegisterRequest, CreateTaskRequest, UpdateTaskRequest, TaskListResponseDto, TaskSummaryDto)
│   │   │   ├── exception/ (GlobalExceptionHandler, ResourceNotFoundException)
│   │   │   ├── model/ (Task, TaskPriority, TaskStatus, User)
│   │   │   ├── repository/ (TaskRepository, UserRepository)
│   │   │   ├── security/ (JwtAuthFilter, JwtService, SecurityConfig)
│   │   │   └── service/ (AuthService, TaskService)
│   │   ├── main/resources/
│   │   │   ├── application.properties
│   │   │   └── schema.sql
│   │   └── test/
│   │       ├── java/com/taskpulse/TaskControllerTest.java
│   │       └── resources/application.properties
│   ├── mvnw / mvnw.cmd
│   └── pom.xml
├── frontend/
│   ├── css/styles.css
│   ├── js/ (config.js, app.js)
│   ├── index.html
│   ├── package.json
│   └── server.js
├── screenshots/
├── .env.example
├── .gitignore
├── Dockerfile
└── docker-compose.yml
```

---

## Prerequisites

- **JDK 21** (or JDK 17+)
- **Node.js 18+** (to run the lightweight frontend dev server)
- **IDE (Optional):** Spring Tool Suite (STS) for `backend/` and Eclipse IDE for `frontend/`
- **Optional:** Docker Desktop or MySQL 8.0

---

## Setup & Run Instructions

### 1. Start the Backend (`backend/`)
**From CLI:**
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
*(macOS/Linux: `./mvnw spring-boot:run`)*

**Or in Spring Tool Suite (STS):**
1. **File → Import → Maven → Existing Maven Projects** → select `backend/`.
2. Right-click `TaskPulseApplication.java` → **Run As → Spring Boot App**.

Backend listens on **`http://localhost:8080`**.  
Health check: `GET http://localhost:8080/api/health` → `{"status":"ok","service":"taskpulse-backend"}`.

### 2. Start the Frontend (`frontend/`)
```powershell
cd frontend
npm start
```
*(Uses Node's built-in `http` module — no `npm install` needed.)*

Open **`http://localhost:3000`** in your browser:
1. Click **Create Account** to register a new user (4 starter tasks are created automatically).
2. You will be redirected to **Sign In** — sign in with your email and password to open your dashboard.

---

## Environment Configuration

Copy `.env.example` to `.env` if overriding defaults (never commit `.env` or secrets):

| Variable | Default | Description |
| --- | --- | --- |
| `PORT` | `8080` | Backend HTTP port |
| `SPRING_DATASOURCE_URL` | `jdbc:sqlite:./data/taskpulse.db` | JDBC URL (`jdbc:mysql://...` for MySQL 8.0) |
| `SPRING_DATASOURCE_USERNAME` | *(empty)* | Database username (for MySQL) |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | Database password (for MySQL) |
| `JWT_SECRET` | *(random 32-byte key if blank)* | Secret key for signing JWTs |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000,...` | Allowed frontend origins |

---

## Database Schema & Sample Data

- SQLite data persists automatically across restarts in `backend/data/taskpulse.db`.
- Migration & schema files are located in `backend/db/`:
  - `backend/db/migrations/001_create_tasks.sql`
  - `backend/db/migrations/002_add_users_and_task_owner.sql`
  - `backend/db/initdb.sql` (SQLite full schema)
  - `backend/db/mysql_schema.sql` (MySQL 8.0 schema)
  - `backend/db/seed.sql` (sample seed SQL)

---

## REST API Reference

### Health & Authentication
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Public | Server health status (`200`) |
| `POST` | `/api/auth/register` | Public | Register user & seed 4 starter tasks (`201`) |
| `POST` | `/api/auth/login` | Public | Authenticate user & return JWT (`200` / `401`) |
| `GET` | `/api/auth/me` | Bearer JWT | Get current authenticated user (`200`) |

### Tasks (`Authorization: Bearer <token>`)
| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/tasks` | List tasks (`status`, `priority`, `search`, `sortBy`, `sortOrder`, `page`, `limit`). Returns `{ tasks, pagination, summary }`. |
| `GET` | `/api/tasks/{id}` | Retrieve single task (`200` or `404`) |
| `POST` | `/api/tasks` | Create task (`201` or `400`) |
| `PUT` | `/api/tasks/{id}` | Full task update (`200`, `400`, or `404`) |
| `PATCH` | `/api/tasks/{id}` | Partial update, e.g. quick status update (`200`, `400`, or `404`) |
| `DELETE` | `/api/tasks/{id}` | Delete task (`200` or `404`) |

---

## Running Tests

```powershell
cd backend
.\mvnw.cmd test
```
Runs `TaskControllerTest` against an isolated in-memory **H2** database covering health checks, `401` enforcement, register/login/me flow, starter task seeding, full CRUD lifecycle, user ownership isolation, filtering/searching, severity-based priority sorting, pagination, and validation errors.

---

## Docker Setup

Run the full application (Spring Boot API + embedded frontend + persistent SQLite volume) in one container:
```powershell
docker compose up --build
```
Then open **`http://localhost:8080`**.

---

## Screenshots

### 1. Create Account & Sign In
![Create Account Screen](screenshots/01-register.png)
![Sign In Screen](screenshots/02-login.png)

### 2. Task Dashboard (Summary Cards, Search & Filters)
![Task Dashboard](screenshots/03-dashboard.jpg)

### 3. Create, View, Edit & Delete Confirmation
![Create New Task Modal](screenshots/04-create-task.jpg)
![Task Details Modal](screenshots/05-task-details.jpg)
![Edit Task Modal](screenshots/06-edit-task.jpg)
![Delete Confirmation Modal](screenshots/07-delete-confirm.jpg)

---

## Review Discussion Notes

- **Frontend–Backend Communication**: Frontend calls `/api/**` using `fetch` with `Authorization: Bearer <jwt>` headers; `SecurityConfig` configures CORS and stateless `JwtAuthFilter` validation.
- **Storage & Validation**: Data persists in SQLite (`./data/taskpulse.db`) or MySQL 8.0 via Spring Data JPA. Validation runs both in the browser and on the server via `@Valid` DTO annotations and strict enum `@JsonCreator` parsing.
- **Error Handling & Testing**: `GlobalExceptionHandler` normalizes errors (`400`, `401`, `404`, `500`) into `{"error": {"message", "details"}}`. `TaskControllerTest` verifies API behavior end-to-end with `MockMvc`.
- **Challenge & Resolution**: Sorting `@Enumerated(EnumType.STRING)` priorities alphabetically orders `HIGH`, `LOW`, `MEDIUM` incorrectly. Resolved using a JPA Criteria `CASE` expression in `TaskService` mapping `LOW=1, MEDIUM=2, HIGH=3`.
- **Next Improvements**: Store JWTs in `HttpOnly; Secure; SameSite=Lax` cookies, introduce Flyway for automated SQL migrations, and add drag-and-drop Kanban board support.
