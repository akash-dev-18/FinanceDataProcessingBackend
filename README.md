# Finance Data Processing and Access Control Backend

This is a backend service for a finance dashboard system, built to fulfill a technical assessment requirement. The application handles user management, financial record keeping, analytics generation, and role-based access control (RBAC).

It demonstrates clean architecture, JWT-based authentication, proper DTO usage, and professional exception handling.

## Setup Process

The project uses Spring Boot 3 and an in-memory H2 database, making local testing fast and frictionless.

### Prerequisites
- Java 21 or higher installed on your machine.
- Maven (`mvn` or the `./mvnw` wrapper).

### Running the Application

1. Clone the repository and navigate to the project root:
   ```bash
   git clone <repo-url>
   cd finance-backend
   ```

2. Build the project:
   ```bash
   ./mvnw clean install
   ```

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

- Server starts on `http://localhost:8080`.
- Swagger UI is available at: `http://localhost:8080/swagger-ui/index.html`.

## API Overview

The API is divided into Auth, Records, and Dashboard components.

### Auth API (`/auth`)
- `POST /auth/register`: Creates a new user with `ROLE_VIEWER` by default. Returns a JWT token.
- `POST /auth/login`: Authenticates a user and returns a JWT token for subsequent API requests.

**Note**: The JWT token must be included as an `Authorization: Bearer <token>` header for all protected endpoints.

### Records API (`/records`)
*Requires Authentication.*

- `POST /records`: Create a financial record. Restricted to `ADMIN`.
- `GET /records`: Retrieve financial records. Filters available: `?type=INCOME`, `?category=Salary`, `?startDate=2024-01-01`, `?endDate=2024-12-31`. Accessible by `ADMIN` and `ANALYST`.
- `PATCH /records/{id}`: Partial update of a record. Restricted to `ADMIN`.
- `DELETE /records/{id}`: Soft delete a record (`isDeleted = true`). Restricted to `ADMIN`.

### Dashboard Summary API (`/dashboard`)
*Requires Authentication. Accessible by `ADMIN` and `ANALYST`.*

- `GET /dashboard/summary`: Returns total income, total expenses, and net balance (non-deleted records only).
- `GET /dashboard/category`: Returns sums grouped by category (e.g., Food, Salary, Utilities).
- `GET /dashboard/recent`: Returns the 5 most recently created financial records.
- `GET /dashboard/monthly-trends`: Returns month-by-month aggregated totals.

## Assumptions
- **In-memory database**: H2 was chosen for easy local testing and zero configuration.
- **Default user roles**: New users are assigned `ROLE_VIEWER` by default. An admin upgrade requires manual intervention or a database update.
- **Soft deletion**: Records are flagged instead of being removed to preserve audit history.
- **Sparse updates**: The PATCH endpoint supports partial updates; a full JSON payload is not required.
- **Aggregation ignores deleted records**: Analytics are calculated only on active rows.

## Technical Decisions & Trade-offs

### 1. Layered Architecture
- **Decision**: Controller -> Service -> Repository -> Entity.
- **Why**: Clear separation of concerns, easier testing, and highly maintainable.
- **Trade-off**: Requires more boilerplate code, but this is acceptable for clarity and scaling.

### 2. DTO + Mapper
- **Decision**: All request/response payloads use DTOs; a Mapper layer handles entity conversion.
- **Why**: Prevents exposing internal entities directly and allows API flexibility.
- **Trade-off**: Requires writing additional mapping classes, but it is worth it for maintainability.

### 3. Soft Delete
- **Decision**: Using an `isDeleted` flag instead of a hard delete mechanism.
- **Why**: Avoids accidental data loss and keeps the audit trail intact.
- **Trade-off**: Requires strictly enforcing filtering in all subsequent queries.

### 4. JWT Authentication
- **Decision**: Stateless JWT implementation for auth.
- **Why**: Readily scalable and frontend-friendly.
- **Trade-off**: Token invalidation (like logging a user out early) is harder; requires strict secret management.

### 5. Role-Based Access Control (RBAC)
- **Decision**: Clearly defined `ADMIN`, `ANALYST`, and `VIEWER` roles.
- **Why**: Clean permission model that is easy to map to endpoints.
- **Trade-off**: Limited fine-grained flexibility (e.g., specific user-to-record ownership is not enforced).

### 6. Aggregation in Service Layer
- **Decision**: Dashboard summaries are computed in the service layer using Java streams.
- **Why**: Simple, highly readable, and avoids writing complex JPA dynamic queries.
- **Trade-off**: Less efficient for large datasets; in a true production setup, this should move to database-level SQL aggregation.

### 7. H2 Database
- **Decision**: In-memory H2 database selected for development.
- **Why**: Quick setup and easy to review by external engineers.
- **Trade-off**: Not persistent across restarts; would need to switch to PostgreSQL or MySQL for production.

### 8. Global Exception Handling
- **Decision**: Global `@RestControllerAdvice` implemented to standardize API errors.
- **Why**: Ensures consistent client responses and keeps controllers absolutely clean of try-catch blocks.
- **Trade-off**: Requires minor initial design effort, but massively reduces clutter.

### 9. OpenAPI (Swagger)
- **Decision**: Integrated Swagger UI with JWT bearer token support.
- **Why**: Makes the API completely self-documenting and easy to test interactively.
- **Trade-off**: Slight configuration overhead, but entirely justified for a technical assessment.

### 10. Simple Runtime Exceptions
- **Decision**: Relied on throwing `RuntimeException` instead of creating multiple custom exception classes.
- **Why**: Simplifies error handling and reduces boilerplate file counts.
- **Trade-off**: Less programmatic granularity, though this is safely covered by the unified global exception handler.

## Possible Improvements for Production
- Switch to a persistent database (PostgreSQL/MySQL).
- Push aggregation queries to the database layer for better performance on large tables.
- Add pagination and search filter support for large records payloads.
- Implement a caching layer (e.g., Redis) for frequently accessed dashboard analytics.
- Use refresh tokens for the JWT system to improve session security.
- Add fine-grained permissions (e.g., letting an Analyst only see their *own* division's records).

## Project Highlights
- Professional layering and strict DTO usage.
- Standardized JWT-based authentication combined with tight RBAC.
- Clean global exception handling eliminating 500 crashes.
- OpenAPI integration with perfectly secured endpoint testing.
- Soft-delete constraints paired with an audit-friendly core design.
- Dashboard analytics and time-series trend computation ready.
