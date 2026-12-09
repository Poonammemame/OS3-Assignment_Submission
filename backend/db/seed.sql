-- Sample seed data for TaskPulse (SQLite / MySQL compatible reference)
-- Note: The application also automatically seeds starter tasks on first startup (demo user)
-- and whenever a new user registers via /api/auth/register.

INSERT INTO tasks (title, description, status, priority, due_date, user_id) VALUES
  ('Finalize database schema and migrations', 'Define SQL tables, constraints, and indexes for tasks and user ownership.', 'DONE', 'HIGH', date('now', '-2 days'), 1),
  ('Build REST API endpoints with validation', 'Implement Spring Boot controllers, DTO validation, and centralized JSON error handling.', 'DONE', 'HIGH', date('now', '-1 days'), 1),
  ('Implement search and multi-filter toolbar', 'Add title search, status filter, priority filter, and sorting controls to the task board.', 'IN_PROGRESS', 'HIGH', date('now', '+1 days'), 1),
  ('Add accessible delete confirmation modal', 'Prompt the user to confirm before permanently deleting any task.', 'IN_PROGRESS', 'MEDIUM', date('now', '+2 days'), 1),
  ('Write MockMvc API integration tests', 'Verify authentication, CRUD lifecycle, validation errors, 404 responses, and pagination.', 'TODO', 'HIGH', date('now', '+3 days'), 1),
  ('Verify responsive mobile and desktop layout', 'Test task cards, filter bar, and modals across mobile and desktop screen sizes.', 'TODO', 'MEDIUM', date('now', '+4 days'), 1),
  ('Prepare Docker Compose deployment setup', 'Package backend and frontend with persistent volume storage for restarts.', 'TODO', 'LOW', date('now', '+5 days'), 1),
  ('Audit overdue task indicators', 'Ensure tasks past their due date that are not Done display a clear overdue badge.', 'TODO', 'HIGH', date('now', '-1 days'), 1);
