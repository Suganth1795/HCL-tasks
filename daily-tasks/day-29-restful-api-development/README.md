# Day 29: RESTful API Development — Part 2 (Content Negotiation, PATCH & Nested Resources)

## Objective
Extend the **Books API** from Day 28 with advanced REST mapping features:
1. **Content Negotiation (`Accept` header)**: Support both `application/json` and `application/xml` responses via `jackson-dataformat-xml` and `produces`/`consumes`.
2. **Partial Updates (`PATCH /api/v1/books/{id}`)**: Update only the non-null fields provided in `PatchBookRequest` while leaving all other fields untouched.
3. **Nested Resources (`GET /api/v1/authors/{id}/books`)**: Retrieve books scoped to a specific author (`200 OK` or `404 Not Found` if the author does not exist).
4. **Updated Postman Collection & MockMvc Tests**.

---

## Directory Structure

```
day-29-restful-api-development/
├── books-api/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/hcl/books/
│       │   │   ├── BooksApiApplication.java
│       │   │   ├── controller/
│       │   │   │   ├── AuthorBooksController.java
│       │   │   │   └── BookController.java
│       │   │   ├── dto/
│       │   │   │   ├── AuthorResponse.java
│       │   │   │   ├── BookResponse.java
│       │   │   │   ├── CreateBookRequest.java
│       │   │   │   ├── PatchBookRequest.java
│       │   │   │   └── UpdateBookRequest.java
│       │   │   ├── mapper/BookMapper.java
│       │   │   ├── model/
│       │   │   │   ├── Author.java
│       │   │   │   └── Book.java
│       │   │   └── service/BookService.java
│       │   └── resources/application.yml
│       └── test/java/com/hcl/books/
│           └── BookControllerPart2Test.java
├── postman_collection.json
└── README.md
```

---

## New & Extended Endpoints

| Method | Endpoint | Headers / Body | Status |
| :---: | :--- | :--- | :---: |
| `GET` | `/api/v1/books/{id}` | `Accept: application/json` or `application/xml` | `200 OK` / `404` |
| `PATCH` | `/api/v1/books/{id}` | Partial JSON/XML `{ "price": 59.99 }` | `200 OK` / `404` |
| `GET` | `/api/v1/authors` | `Accept: application/json` or `application/xml` | `200 OK` |
| `GET` | `/api/v1/authors/{id}/books` | `Accept: application/json` or `application/xml` | `200 OK` / `404` |

---

## How to Run & Test

```bash
cd books-api
mvn test
mvn spring-boot:run
```
Import `postman_collection.json` into Postman to test JSON/XML content negotiation, `PATCH`, and `/api/v1/authors/1/books`.
