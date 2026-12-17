# Day 28: RESTful API Development — Part 1 (Books API)

## Objective
Build a Spring Boot **Books API** backed by in-memory storage (`ConcurrentHashMap` + `AtomicLong`) with:
- Clean DTO records (`CreateBookRequest`, `UpdateBookRequest`, `BookResponse`) separated from domain entities (`Book`) via `BookMapper`.
- Full CRUD endpoints + search with `@RequestParam` (`title`, `author`, `genre`).
- `201 Created` with `Location` header on `POST`.
- `204 No Content` on `DELETE` (and `404 Not Found` when missing).
- Postman collection (`postman_collection.json`) and `MockMvc` automated tests.

---

## Directory Structure

```
day-28-restful-api-development/
├── books-api/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/hcl/books/
│       │   │   ├── BooksApiApplication.java
│       │   │   ├── controller/BookController.java
│       │   │   ├── dto/
│       │   │   │   ├── BookResponse.java
│       │   │   │   ├── CreateBookRequest.java
│       │   │   │   └── UpdateBookRequest.java
│       │   │   ├── mapper/BookMapper.java
│       │   │   ├── model/Book.java
│       │   │   └── service/BookService.java
│       │   └── resources/application.yml
│       └── test/java/com/hcl/books/
│           └── BookControllerTest.java
├── postman_collection.json
└── README.md
```

---

## Endpoints Summary

| Method | Endpoint | Description | Success Status |
| :---: | :--- | :--- | :---: |
| `GET` | `/api/v1/books` | List all books or filter by `?title=&author=&genre=` | `200 OK` |
| `GET` | `/api/v1/books/{id}` | Fetch a single book by ID | `200 OK` / `404` |
| `POST` | `/api/v1/books` | Create a new book | `201 Created` + `Location` |
| `PUT` | `/api/v1/books/{id}` | Replace an existing book | `200 OK` / `404` |
| `DELETE` | `/api/v1/books/{id}` | Delete a book | `204 No Content` / `404` |

---

## How to Run & Test

```bash
cd books-api
mvn test
mvn spring-boot:run
```
Import `postman_collection.json` into Postman to run all 6 requests against `http://localhost:8080/api/v1/books`.
