# Day 31: API Documentation (OpenAPI 3.0 & Swagger UI)

## Objective
Integrate **springdoc-openapi** into the Books API with rich `@Operation`, `@ApiResponse`, and `@Schema` annotations, expose **Swagger UI** (`http://localhost:8080/swagger-ui.html`), and export + validate `openapi.json`.

---

## Directory Structure

```
day-31-api-documentation/
├── books-api/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/hcl/books/
│       │   ├── BooksApiApplication.java
│       │   ├── config/OpenApiConfig.java
│       │   ├── controller/BookController.java
│       │   └── dto/BookDto.java
│       └── resources/application.yml
├── openapi.json
└── README.md
```

---

## Swagger UI & Validation

1. Start the app:
   ```bash
   cd books-api
   mvn spring-boot:run
   ```
2. Open Swagger UI: `http://localhost:8080/swagger-ui.html`
3. Export OpenAPI JSON:
   ```bash
   curl http://localhost:8080/v3/api-docs -o openapi.json
   ```
4. Validate `openapi.json` with Redocly or Swagger Validator:
   ```bash
   npx @redocly/cli lint openapi.json
   ```
