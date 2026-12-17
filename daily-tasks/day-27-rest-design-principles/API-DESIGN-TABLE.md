# School Library REST API Design Table & Endpoint Critique

## 1. Domain Resources (`/api/v1`)
- **Books** (`/api/v1/books`)
- **Authors** (`/api/v1/authors`)
- **Members** (`/api/v1/members`)
- **Loans** (`/api/v1/loans` and nested `/api/v1/members/{memberId}/loans`)

---

## 2. School Library REST API Design Table

| # | Resource / Use Case | Method | URI | Query / Request Body | Success Status | Error Statuses | Safe | Idempotent |
| :---: | :--- | :---: | :--- | :--- | :--- | :--- | :---: | :---: |
| 1 | List / Search books | `GET` | `/api/v1/books` | `?title=&author=&available=true&page=0&size=20` | `200 OK` | `400` | Yes | Yes |
| 2 | Get single book | `GET` | `/api/v1/books/{bookId}` | Path `bookId` | `200 OK` | `404` | Yes | Yes |
| 3 | Add new book | `POST` | `/api/v1/books` | JSON `{ isbn, title, authorId, copies }` | `201 Created` (`Location` header) | `400`, `409`, `422` | No | No |
| 4 | Replace book details | `PUT` | `/api/v1/books/{bookId}` | Full JSON `{ isbn, title, authorId, copies }` | `200 OK` | `400`, `404`, `422` | No | Yes |
| 5 | Partially update book | `PATCH` | `/api/v1/books/{bookId}` | Partial JSON `{ copies }` | `200 OK` | `400`, `404`, `422` | No | Yes |
| 6 | Remove book from catalog | `DELETE` | `/api/v1/books/{bookId}` | Path `bookId` | `204 No Content` | `404`, `409` (if active loans) | No | Yes |
| 7 | List books by author | `GET` | `/api/v1/authors/{authorId}/books` | Path `authorId` | `200 OK` | `404` | Yes | Yes |
| 8 | Register library member | `POST` | `/api/v1/members` | JSON `{ studentCode, fullName, email, grade }` | `201 Created` (`Location` header) | `400`, `409` | No | No |
| 9 | List member's loans | `GET` | `/api/v1/members/{memberId}/loans` | `?status=ACTIVE` | `200 OK` | `404` | Yes | Yes |
| 10 | Borrow a book (create loan) | `POST` | `/api/v1/loans` | JSON `{ memberId, bookId, dueDate }` | `201 Created` (`Location` header) | `400`, `404`, `409` (no copies left) | No | No |
| 11 | Return a borrowed book | `PATCH` | `/api/v1/loans/{loanId}` | JSON `{ "status": "RETURNED" }` | `200 OK` | `404`, `409` (already returned) | No | Yes |

---

## 3. Critique & Fix of 10 Badly Designed Endpoints

| # | Bad Endpoint | Why It Violates REST Principles | Fixed RESTful Endpoint & Status Code |
| :---: | :--- | :--- | :--- |
| **1** | `GET /deleteBook?id=5` | Uses safe/cacheable `GET` for a destructive mutation; puts verb `delete` in URL; uses query param instead of path resource ID. | `DELETE /api/v1/books/5` $\to$ `204 No Content` |
| **2** | `POST /getAllBooks` | Uses non-idempotent `POST` for a read-only operation; verb `getAll` in URI; not cacheable. | `GET /api/v1/books` $\to$ `200 OK` |
| **3** | `PUT /api/v1/book/update` | Singular noun `book`; redundant verb `update`; missing `{bookId}` resource identifier. | `PUT /api/v1/books/{bookId}` $\to$ `200 OK` |
| **4** | `GET /api/v1/books/searchByTitle?title=Java` | Action-oriented path `searchByTitle`; filtering belongs as query parameter on the collection resource. | `GET /api/v1/books?title=Java` $\to$ `200 OK` |
| **5** | `POST /api/v1/books/createNew` (returns `200 OK` with `"Created"`) | Verb `createNew` in URI; returns `200` instead of `201 Created` with `Location` header. | `POST /api/v1/books` $\to$ `201 Created` + `Location: /api/v1/books/{id}` |
| **6** | `GET /api/v1/fetchMemberLoans?memberId=12` | Verb `fetch`; ignores natural parent-child resource nesting (`members/{id}/loans`). | `GET /api/v1/members/12/loans` $\to$ `200 OK` |
| **7** | `POST /api/v1/loans/returnLoan/12` | Action verb `returnLoan` in URI; returning a loan is a state update on an existing loan resource. | `PATCH /api/v1/loans/12` (`{"status":"RETURNED"}`) $\to$ `200 OK` |
| **8** | `DELETE /api/v1/books/99` (returns `200 OK` `{ "error": "Not found" }`) | Masks a missing resource error inside a `200 OK` envelope instead of using standard HTTP semantics. | `DELETE /api/v1/books/99` $\to$ `404 Not Found` (`ProblemDetail`) |
| **9** | `POST /api/v1/members` on duplicate email (returns `500 Internal Server Error`) | Unhandled DB constraint surfaces as `500` instead of client conflict status. | `POST /api/v1/members` $\to$ `409 Conflict` |
| **10** | `GET /books_list_v1` | Underscores instead of lowercase kebab/plural nouns; inconsistent versioning instead of `/api/v1/...`. | `GET /api/v1/books` $\to$ `200 OK` |
