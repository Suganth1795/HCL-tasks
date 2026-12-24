# Day 33: Spring Data JPA — Part 2 (Relationships, N+1 Fix, Pagination, `@Transactional` & `@Version`)

## Objective
Extend the JPA layer with:
- Bidirectional **`Author` (`@OneToMany`) <-> `Book` (`@ManyToOne`)** relationship
- **N+1 fix** using `LEFT JOIN FETCH` (`AuthorRepository.findAllWithBooks`)
- **Pagination & Sorting** via `Pageable` / `Page<Book>`
- **Transactional Rollback**: `BorrowService.borrowBook()` rolls back `availableCopies` when a downstream runtime exception occurs
- **Optimistic Locking (`@Version`)**: Demonstrated in `LibraryJpaPart2Test.optimisticLockingVersionConflictThrowsException()`

---

## How to Run Tests

```bash
cd books-api
mvn test
```
