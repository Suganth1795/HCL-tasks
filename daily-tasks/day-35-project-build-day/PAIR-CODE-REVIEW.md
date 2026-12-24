# Day 35: Pair Code Review Report (Module 6 Concept Mandate Rows 5–6)

## 1. Review Scope & Checklist (Spring Boot Layers & REST Standards)

| Check ID | Concept Mandate Criteria | Verification Standard |
| :---: | :--- | :--- |
| **C1** | **Spring Core & DI** | Constructor injection only (`private final`), no `@Autowired` field injection |
| **C2** | **Configuration & Profiles** | Externalized settings via `@ConfigurationProperties`, `dev`/`prod` profiles in `application*.yml` |
| **C3** | **REST Design & Verbs** | Plural noun URIs (`/api/v1/...`), `201 Created` + `Location`, `204 No Content` on `DELETE` |
| **C4** | **DTO Separation** | Request/Response DTO `record`s used; JPA `@Entity` classes never exposed directly |
| **C5** | **Validation & Error Handling** | `@Valid` on all `@RequestBody` payloads; `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` |
| **C6** | **OpenAPI Documentation** | Swagger UI enabled; `@Operation`, `@ApiResponse`, and `@Schema` examples on endpoints |
| **C7** | **JPA & Transactions** | Flyway migrations (`ddl-auto: validate`), pagination (`Pageable`), `JOIN FETCH` for N+1, `@Transactional` + `@Version` |

---

## 2. Pair Review Findings & Resolution Log (PR Review Comments)

| # | File / Component | Reviewer Comment | Severity | Resolution Applied | Status |
| :-: | :--- | :--- | :---: | :--- | :---: |
| **1** | `OrderController.java` | `createOrder` returns `200 OK` instead of `201 Created` with `Location` header | Major | Switched to `ResponseEntity.created(location).body(response)` using `ServletUriComponentsBuilder` | Resolved ✅ |
| **2** | `OrderService.java` | Field injection `@Autowired private OrderRepository repo;` used | Minor | Replaced with `private final` field and constructor injection | Resolved ✅ |
| **3** | `OrderController.java` | `GET /api/v1/orders` returns unbounded `List<Order>` entity | Major | Added `Pageable` parameter and mapped to `Page<OrderResponse>` DTO | Resolved ✅ |
| **4** | `CreateOrderRequest.java` | Missing `@NotNull` / `@Positive` on `quantity` and `@Valid` on controller | Major | Added Bean Validation constraints + `@Valid` + `ProblemDetail` handler | Resolved ✅ |
| **5** | `OrderRepository.java` | Calling `order.getItems()` inside loop triggers N+1 queries | Major | Added `@Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items")` | Resolved ✅ |
| **6** | `InventoryService.java` | Stock deduction method missing `@Transactional` and `@Version` | Critical | Added `@Transactional` and `@Version` optimistic lock column in Flyway `V2` migration | Resolved ✅ |
