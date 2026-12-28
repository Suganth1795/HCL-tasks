# Day 38: JWT Authentication (`/auth/login`, `/auth/refresh`, `/auth/logout`)

## Objective
Implement stateless JWT authentication with:
- `POST /auth/login` issuing a **5-minute access token** (`300s`) and **7-day refresh token**
- `OncePerRequestFilter` (`JwtAuthenticationFilter`) validating Bearer tokens
- `POST /auth/refresh` issuing a fresh 5-minute access token
- `POST /auth/logout` revoking tokens via `TokenRevocationService`
- Rejection of tampered, expired, and logged-out tokens (`401 Unauthorized`)
- Sequence diagram ([AUTH-FLOW-SEQUENCE.md](AUTH-FLOW-SEQUENCE.md)) and Postman collection ([postman_collection.json](postman_collection.json))

## How to Run Tests
```bash
cd jwt-auth-api
mvn test
```
