# Error Response Samples (RFC 7807 `ProblemDetail`)

All error responses from `GlobalExceptionHandler` (`@RestControllerAdvice`) return `Content-Type: application/problem+json` and never expose raw `500` errors for invalid client input.

---

## 1. `400 Bad Request` — Bean Validation & Custom `@ValidIsbn` Failure

**Request**: `POST /api/v1/books`
```json
{
  "isbn": "bad-isbn-123",
  "title": "",
  "author": "A",
  "genre": "Programming",
  "publishedYear": 1200,
  "price": -15.00
}
```

**Response (`400 Bad Request`)**:
```json
{
  "type": "https://api.hcl-library.com/errors/validation-failed",
  "title": "Validation Error",
  "status": 400,
  "detail": "Request validation failed for 5 field(s).",
  "instance": "/api/v1/books",
  "timestamp": "2026-12-19T05:50:00Z",
  "errors": [
    {
      "field": "isbn",
      "rejectedValue": "bad-isbn-123",
      "message": "Invalid ISBN format. Expected a valid ISBN-10 or ISBN-13 (e.g., 978-0134685991)."
    },
    {
      "field": "title",
      "rejectedValue": "",
      "message": "Title is required"
    },
    {
      "field": "author",
      "rejectedValue": "A",
      "message": "Author must be between 2 and 80 characters"
    },
    {
      "field": "publishedYear",
      "rejectedValue": 1200,
      "message": "Published year must be 1450 or later"
    },
    {
      "field": "price",
      "rejectedValue": -15.0,
      "message": "Price must be greater than 0"
    }
  ]
}
```

---

## 2. `400 Bad Request` — Invalid Path Parameter Type

**Request**: `GET /api/v1/books/not-a-number`

**Response (`400 Bad Request`)**:
```json
{
  "type": "https://api.hcl-library.com/errors/invalid-parameter",
  "title": "Invalid Parameter Type",
  "status": 400,
  "detail": "Parameter 'id' received invalid value 'not-a-number'.",
  "instance": "/api/v1/books/not-a-number",
  "timestamp": "2026-12-19T05:51:00Z"
}
```

---

## 3. `404 Not Found` — Missing Book Resource

**Request**: `GET /api/v1/books/9999`

**Response (`404 Not Found`)**:
```json
{
  "type": "https://api.hcl-library.com/errors/book-not-found",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "Book with id 9999 was not found",
  "instance": "/api/v1/books/9999",
  "timestamp": "2026-12-19T05:52:00Z"
}
```

---

## 4. `409 Conflict` — Duplicate ISBN

**Request**: `POST /api/v1/books` with existing ISBN `978-0134685991`

**Response (`409 Conflict`)**:
```json
{
  "type": "https://api.hcl-library.com/errors/duplicate-isbn",
  "title": "Duplicate Resource",
  "status": 409,
  "detail": "A book with ISBN '978-0134685991' already exists",
  "instance": "/api/v1/books",
  "timestamp": "2026-12-19T05:53:00Z"
}
```
