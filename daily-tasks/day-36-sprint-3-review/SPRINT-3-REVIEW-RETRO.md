# Day 36: Sprint 3 Review — Swagger Demo & Retrospective

## 1. 5-Minute Swagger UI Demo Script

1. **Open Swagger UI**: `http://localhost:8080/swagger-ui.html` (OpenAPI spec at `/v3/api-docs`).
2. **List & Filter (`GET /api/v1/books`)**: Demonstrate `200 OK` response with `BookResponse` DTOs.
3. **Create (`POST /api/v1/books`)**: Send valid ISBN-13 payload $\to$ verify `201 Created` and `Location` header.
4. **Validation (`POST /api/v1/books`)**: Send invalid ISBN / negative price $\to$ verify `400 Bad Request` RFC 7807 `ProblemDetail` with field `errors` array (never `500`).
5. **Missing Resource (`GET /api/v1/books/9999`)**: Verify `404 Not Found` `ProblemDetail`.
6. **Delete (`DELETE /api/v1/books/{id}`)**: Verify `204 No Content`.

---

## 2. Checkpoint Q&A (2 Questions)

1. **Why do we separate Request/Response DTO `record`s from JPA `@Entity` classes?**
   - Prevents over-posting / mass-assignment vulnerabilities, hides internal DB columns (`version`, audit timestamps), and decouples the public API contract from database schema refactoring.
2. **How do we prevent N+1 queries and lost updates in Spring Data JPA?**
   - Use `JOIN FETCH` (or `@EntityGraph`) on parent-child queries so associations load in a single `SELECT`, and combine `@Transactional` with `@Version` optimistic locking on concurrent updates.

---

## 3. Sprint 3 Retrospective

### What Went Well
- Clean layered architecture (`Controller -> Service -> Repository`) with strict constructor injection.
- Consistent RFC 7807 `ProblemDetail` error responses across all validation and domain exceptions.
- Flyway migrations (`V1`, `V2`) kept MySQL schemas reproducible with `ddl-auto: validate`.

### What to Improve
- Add automated integration tests for every new endpoint before opening PRs.
- Externalize all environment-specific credentials and secrets via environment variables.

### Action Items for Sprint 4
- Introduce Spring Security (`BCrypt`, RBAC, JWT) in Day 37–38.
- Add comprehensive JUnit 5 & Mockito unit tests in Sprint 4.
