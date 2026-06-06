# Construction Worker Attendance & Overtime Management System

This project extends the existing Spring Boot employee/student management backend into a construction worker attendance and overtime management system.

## Tech Stack

- Java 17 source target
- Spring Boot 2.4.3
- Spring Web
- Spring Data JPA
- PostgreSQL
- Redis
- Maven
- Lombok

## Forked HRMS

This submission extends the Amigoscode Spring Boot fullstack professional employee/student management project because it already has a clean Spring Boot + JPA + PostgreSQL structure with controller, service, repository, and entity layers.

## Setup

### PostgreSQL

Create a local database:

```sql
CREATE DATABASE hrms_db;
```

For local development, keep your real password in this ignored file:

```text
src/main/resources/application-local.properties
```

Use:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/hrms_db
spring.datasource.username=postgres
spring.datasource.password=your_local_postgres_password
```

Hibernate is configured with:

```properties
spring.jpa.hibernate.ddl-auto=update
```

### Redis

Run Redis locally on port `6379`.

```bash
redis-server
```

The app stores active workers in Redis with a 16-hour TTL:

```text
attendance:active:{workerId}
```

If Redis is unavailable, clock-in and clock-out still complete. The active workers endpoint returns an empty list instead of failing.

## Run

```bash
mvn "-P!build-frontend" spring-boot:run
```

The backend starts on:

```text
http://localhost:8080
```

### Run From STS

Spring Tool Suite can run `DemoApplication` normally. The default config imports `application-local.properties` automatically when that file exists.

## Build And Test

```bash
mvn "-P!build-frontend" test
```

The frontend Maven profile is disabled here so backend verification does not depend on Node/npm downloads.

## Postman Collection

Import this collection into Postman and run the requests in order:

```text
postman/hrms-backend-assignment.postman_collection.json
```

## Core APIs

### Workers

Create worker:

```http
POST /api/workers
```

```json
{
  "name": "Ravi Kumar",
  "phone": "9876543210",
  "designation": "MASON",
  "dailyWageRate": 800,
  "active": true
}
```

Update worker:

```http
PUT /api/workers/{workerId}
```

Updating a worker removes stale active-worker Redis cache.

### Sites

Create site:

```http
POST /api/sites
```

```json
{
  "siteName": "Metro Tower Phase 1",
  "location": "Hyderabad",
  "active": true
}
```

### Clock In

```http
POST /api/attendance/clock-in
```

```json
{
  "workerId": 1,
  "siteId": 1
}
```

Validations:

- worker exists
- worker is active
- site exists
- site is active
- worker is not already clocked in
- optional `clockInTime` is not in the future

### Clock Out

```http
POST /api/attendance/clock-out
```

```json
{
  "workerId": 1
}
```

Optional test/admin timestamp:

```json
{
  "workerId": 1,
  "clockOutTime": "2026-06-06T20:00:00"
}
```

Clock-out calculates total hours, overtime hours, overtime payout, creates a pending overtime entry, and removes the active worker from Redis after the database commit.

### Active Workers

```http
GET /api/attendance/active
```

This endpoint reads only from Redis, not PostgreSQL.

### Attendance History

```http
GET /api/attendance/log?workerId=1&from=2026-06-01&to=2026-06-30&page=0&size=20
```

Uses `Pageable` and `@EntityGraph` to avoid `findAll()` and the N+1 query problem.

### Overtime Summary

```http
GET /api/overtime/summary/{workerId}?month=2026-05
```

Returns total overtime hours, total amount, settlement status, and daily breakdown.

The older style also works:

```http
GET /api/overtime/summary/{workerId}?year=2026&month=5
```

### Overtime Settlement

```http
POST /api/overtime/settle/{workerId}?month=2026-05
```

Rules:

- current and future months cannot be settled
- already-settled overtime cannot be settled again
- settlement runs in a single `@Transactional` method
- SMS notification is triggered with `@TransactionalEventListener` only after commit

## Overtime Rules

- Standard shift: 8 hours
- First 2 overtime hours: 1.5x hourly wage
- Remaining overtime hours: 2x hourly wage
- Monthly overtime cap: 60 payable hours per worker

If a worker already has 58 payable overtime hours in a month and works 5 more overtime hours, only 2 hours are stored as payable overtime for that month.

## Error Response

Errors return structured JSON:

```json
{
  "error": "DUPLICATE_CLOCK_IN",
  "message": "Worker already clocked in",
  "timestamp": "2026-06-06T11:00:00"
}
```

Status codes used include `400`, `404`, and `409`.

## Production Fixes Covered

- LF-201: CORS configured for `http://localhost:3000`
- LF-202: Redis failures are handled gracefully with timeout config and cache error handling
- LF-203: Attendance history uses pagination plus `@EntityGraph`
- LF-204: SMS notification uses `@TransactionalEventListener(AFTER_COMMIT)`
- LF-205: HikariCP tuning added for the local PostgreSQL configuration

## Design Decisions

- Redis is used for active workers because the active list changes frequently and must expire automatically if clock-out is missed.
- PostgreSQL remains the source of truth for attendance logs and overtime payment records.
- Overtime settlement is transactional so payout status changes are all-or-nothing.
- The active Redis cache is updated after database commit to avoid showing workers as active when a transaction fails.
- Overtime entries store the effective overtime rate for each attendance record while the amount still follows the 1.5x and 2x tier calculation.

## AI Tools Used

OpenAI Codex was used for code assistance, architecture extension, README drafting, and backend build verification. Final implementation decisions were aligned to the existing Spring Boot controller-service-repository structure.

## Diagram Checklist

For the mandatory hand-drawn diagram, include:

- worker
- supervisor
- payroll operator
- controller
- service
- repository
- PostgreSQL
- Redis
- SMS flow
- transaction flow
