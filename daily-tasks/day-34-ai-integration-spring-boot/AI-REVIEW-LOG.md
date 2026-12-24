# Day 34: AI Review Log — Spring Boot CRUD Module Audit

## 1. Single-Prompt Generation Input
> **Prompt**: *"Create a Spring Boot REST CRUD module for managing training courses with Course entity, repository, service, and controller."*

---

## 2. REST + Validation Checklist Audit (6 Issues Found & Fixed)

| # | Category | AI-Generated Defect | Checklist Violation | Fixed Implementation |
| :-: | :--- | :--- | :--- | :--- |
| **1** | **DTO Boundary** | Controller accepted & returned `@Entity Course` directly | Entities must never be exposed in API contracts (over-posting / schema coupling) | Added `CreateCourseRequest` & `CourseResponse` Java records + mapper methods |
| **2** | **REST Naming & Verb** | `GET /api/courses/deleteCourse?id=1` | Verbs in URL; `GET` used for destructive state change | Changed to `DELETE /api/v1/courses/{id}` returning `204 No Content` |
| **3** | **Status Codes** | `POST` returned `200 OK` without `Location` header | Resource creation must return `201 Created` + `Location` URI | Used `ResponseEntity.created(location).body(created)` |
| **4** | **Validation & Errors** | Missing `@Valid`, `@NotBlank`, `@Positive`, and global error handler | Invalid input caused `500` or persisted blank titles/negative fees | Added Jakarta Validation annotations + `@Valid` + `GlobalExceptionHandler` returning `400 ProblemDetail` |
| **5** | **Dependency Injection** | Used `@Autowired` field injection on controller and service | Field injection hides dependencies and complicates unit testing | Switched to **constructor injection** with `private final` fields |
| **6** | **Pagination & Transactions** | Unbounded `List<Course> findAll()` and missing `@Transactional` | Unbounded queries risk OOM; multi-step writes lack atomicity | Added `Pageable` (`Page<CourseResponse>`) on listing and `@Transactional` on service methods |
