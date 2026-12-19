# Day 30: Validation & Error Handling — Books API (`@ValidIsbn` + `ProblemDetail`)

## Objective
Add Jakarta Bean Validation (`@NotBlank`, `@Size`, `@Min`, `@Max`, `@Positive`), a custom **`@ValidIsbn`** constraint annotation (`IsbnValidator` verifying ISBN-10 and ISBN-13 checksums), and a global **`@RestControllerAdvice`** (`GlobalExceptionHandler`) returning **RFC 7807 `ProblemDetail`** responses with structured field errors so invalid input always returns `400` (never `500`).

---

## Directory Structure

```
day-30-validation-error-handling/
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
│       │   │   │   ├── PatchBookRequest.java
│       │   │   │   └── UpdateBookRequest.java
│       │   │   ├── exception/
│       │   │   │   ├── BookNotFoundException.java
│       │   │   │   ├── DuplicateIsbnException.java
│       │   │   │   └── GlobalExceptionHandler.java
│       │   │   ├── mapper/BookMapper.java
│       │   │   ├── model/Book.java
│       │   │   ├── service/BookService.java
│       │   │   └── validation/
│       │   │       ├── IsbnValidator.java
│       │   │       └── ValidIsbn.java
│       │   └── resources/application.yml
│       └── test/java/com/hcl/books/
│           └── BookValidationTest.java
├── ERROR-RESPONSE-SAMPLES.md
└── README.md
```

---

## How to Run & Verify

```bash
cd books-api
mvn test
mvn spring-boot:run
```
