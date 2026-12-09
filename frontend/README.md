# TaskPulse — Full-Stack Task Manager (Frontend)

Responsive web frontend built with **Vanilla HTML5**, **CSS3**, and **ES6+ JavaScript** for the TaskPulse Spring Boot backend.

- **Frontend Path (Eclipse):** `C:\Users\pmema\eclipse-OS3\task-manager-frontend`
- **Backend Path (STS):** `C:\Users\pmema\Documents\OS3\task-manager-backend`

## Features

- Sign In & Create Account with field-level validation
- Live summary cards (Total, To Do, In Progress, Completed, Overdue) with click-to-filter
- Real-time debounced search by title, status & priority filters, sorting, and pagination
- Create / Edit task modal, Task Details modal, quick inline status dropdown, and Delete confirmation modal
- Clear loading, empty, error-with-retry, and toast notification states
- Responsive desktop & mobile layout

## Running in Eclipse / CLI

1. Start the backend first (`C:\Users\pmema\Documents\OS3\task-manager-backend` in STS or `.\mvnw.cmd spring-boot:run`) so it listens on `http://localhost:8080`.
2. Start the frontend server (zero external npm dependencies required):
   ```powershell
   cd C:\Users\pmema\eclipse-OS3\task-manager-frontend
   npm start
   ```
3. Open **`http://localhost:3000`** in your browser (or Eclipse internal web browser).

To point the frontend at a different backend URL, update `js/config.js` or set `localStorage.setItem('taskpulse_api_url', 'http://localhost:8080')`.
