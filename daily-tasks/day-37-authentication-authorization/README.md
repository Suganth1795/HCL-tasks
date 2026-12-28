# Day 37: Authentication & Authorization (Spring Security)

## Objective
Secure the Books API with:
- In-DB users (`app_users` table) and `BCryptPasswordEncoder`
- `CustomUserDetailsService` loading `ROLE_USER` and `ROLE_ADMIN`
- URL-based authorization + `@PreAuthorize` method security
- Custom `401 Unauthorized` and `403 Forbidden` JSON error responses

## How to Run Tests
```bash
cd books-api
mvn test
```
