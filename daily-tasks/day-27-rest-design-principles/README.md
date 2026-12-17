# Day 27: REST Design Principles — School Library API Design Review

## Objective
Design a clean, resource-oriented REST API for a **School Library** domain following REST architectural constraints (statelessness, resource nouns, plural paths, `/api/v1` versioning, safe/idempotent HTTP methods, and proper HTTP status codes), and critique and fix **10 badly designed endpoints**.

---

## Directory Structure

```
day-27-rest-design-principles/
├── API-DESIGN-TABLE.md     # Full School Library API design table + 10 bad-endpoint critiques & fixes
└── README.md               # REST principles summary & HTTP status code reference
```

---

## Core REST Design Rules Applied

1. **Resources, Not Actions**: Use plural nouns (`/api/v1/books`, `/api/v1/loans`) instead of verbs (`/deleteBook`, `/createNew`).
2. **Safe & Idempotent Semantics**:
   - **Safe & Idempotent**: `GET`, `HEAD`
   - **Idempotent (not safe)**: `PUT`, `DELETE`, `PATCH` (when designed with deterministic field replacement)
   - **Neither safe nor idempotent**: `POST`
3. **Accurate HTTP Status Codes**:
   - `200 OK`: Successful `GET`, `PUT`, `PATCH`
   - `201 Created`: Successful `POST` with `Location` response header
   - `204 No Content`: Successful `DELETE`
   - `400 Bad Request` / `422 Unprocessable Entity`: Malformed payload or validation failure
   - `404 Not Found`: Missing resource
   - `409 Conflict`: Duplicate ISBN/email or business-state conflict (e.g., deleting a book with active loans)
   - `500 Internal Server Error`: Unexpected server fault only
4. **Statelessness & Versioning**: Prefix endpoints with `/api/v1/...` and never rely on server-side HTTP session state.
