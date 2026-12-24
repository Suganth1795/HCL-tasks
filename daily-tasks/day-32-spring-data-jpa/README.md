# Day 32: Spring Data JPA — Part 1 (MySQL + Flyway)

## Objective
Connect the Books API to **MySQL** using **Spring Data JPA** and **Flyway** schema migrations:
- `@Entity` (`Book`) mapped to `books` table (`ddl-auto: validate`)
- `BookRepository` extending `JpaRepository<Book, Long>`
- Derived query method `findByAuthorContainingIgnoreCase(String author)`
- Custom JPQL `@Query` (`findAffordableBooks`)
- Flyway migrations `V1__create_books_table.sql` and `V2__seed_books.sql`

---

## How to Run

```bash
cd books-api
mvn spring-boot:run
```
Ensure MySQL is running on `localhost:3306` (override credentials via `DB_USER` / `DB_PASSWORD`).
