# Day 40: JUnit 5 — `FeeCalculator` Test Suite

## Objective
Write thorough unit tests for `FeeCalculator` using **JUnit 5**:
- Arrange-Act-Assert structure
- Lifecycle hooks (`@BeforeAll`, `@BeforeEach`, `@AfterEach`)
- `@DisplayName`, `assertEquals`, `assertThrows`, `assertAll`
- `@ParameterizedTest` with `@CsvSource` (**10 cases** covering normal values, slab boundaries `0/1/5/6/15/16/30/50`, cap, and `STANDARD`/`PREMIUM` tiers) + `@MethodSource` for negative inputs

## How to Run Tests
```bash
cd fee-calculator
mvn test
```
