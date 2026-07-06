# Expense Tracker — Backend

5-layered Spring Boot backend (Controller → DTO → Service → Repository → Entity/DB) with MySQL and minimal JWT auth.

## Setup

1. Create MySQL database (or let it auto-create):
   ```sql
   CREATE DATABASE expense_tracker;
   ```

2. Update `src/main/resources/application.properties` with your MySQL username/password.

3. Run:
   ```bash
   mvn spring-boot:run
   ```

Backend runs on `http://localhost:8080`.

## Endpoints

- `POST /api/auth/register` — { username, email, password }
- `POST /api/auth/login` — { username, password }
- `GET /api/expenses` — list (optional query params: start, end, categoryId)
- `POST /api/expenses` — { amount, description, date, categoryId }
- `PUT /api/expenses/{id}`
- `DELETE /api/expenses/{id}`
- `GET /api/expenses/summary` — total by category
- `GET /api/categories`
- `POST /api/categories` — { name }
- `DELETE /api/categories/{id}`

All `/api/expenses/**` and `/api/categories/**` routes require `Authorization: Bearer <token>` header.

## Deployment (MySQL-friendly options)
- **Railway**: offers free MySQL + easy Docker/Maven deploys
- **Aiven**: free MySQL tier, pair with Render for the app
- Render's native DB is Postgres-only — use Railway or an external MySQL if deploying there
# expense_tracker
