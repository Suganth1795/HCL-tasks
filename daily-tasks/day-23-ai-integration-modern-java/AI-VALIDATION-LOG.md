# AI Validation Log — Day 23 (Modern Java Streams + SQL)

This log documents **3 AI-generated Java Stream pipelines** and **3 AI-generated SQL reports** created from written requirements, tested against deterministic datasets with known expected answers, and corrected.

---

## Part 1: Java Stream Pipelines Validation (`StreamValidationLab.java`)

**Test Dataset (5 `OrderRecord` rows)**:
- `ORD-01` | `CUST-A` | `Electronics` | `$500.00` | `COMPLETED`
- `ORD-02` | `CUST-A` | `Books` | `$50.00` | `COMPLETED`
- `ORD-03` | `CUST-B` | `Electronics` | `$300.00` | `COMPLETED`
- `ORD-04` | `CUST-B` | `Books` | `$40.00` | `CANCELLED`
- `ORD-05` | `CUST-C` | `Home` | `$200.00` | `PENDING`

### Stream Case 1 — Completed Revenue by Category
- **Requirement**: Compute total `COMPLETED` revenue grouped by `category`.
- **Expected Answer**: `{Electronics=800.0, Books=50.0}`
- **AI Error Found**: Used `.peek()` / `.forEach()` mutating an external `Map`/`List` (side effect anti-pattern; breaks under `.parallelStream()`).
- **Corrected Version**:
  ```java
  orders.stream()
        .filter(o -> "COMPLETED".equals(o.status()))
        .collect(Collectors.groupingBy(
            OrderRecord::category,
            Collectors.summingDouble(OrderRecord::amount)
        ));
  ```
- **Verification**: `PASS` (matches expected map `{Electronics=800.0, Books=50.0}`).

### Stream Case 2 — Total Non-Cancelled Spend per Customer
- **Requirement**: Return a sorted map of `customerId -> total non-cancelled spend`.
- **Expected Answer**: `{CUST-A=550.0, CUST-B=300.0, CUST-C=200.0}`
- **AI Error Found**: Used `Collectors.toMap(OrderRecord::customerId, OrderRecord::amount)` without a merge function, throwing `IllegalStateException: Duplicate key CUST-A`.
- **Corrected Version**:
  ```java
  orders.stream()
        .filter(o -> !"CANCELLED".equals(o.status()))
        .collect(Collectors.toMap(
            OrderRecord::customerId,
            OrderRecord::amount,
            Double::sum,
            TreeMap::new
        ));
  ```
- **Verification**: `PASS` (reproduced `IllegalStateException` on AI code; corrected pipeline returns `{CUST-A=550.0, CUST-B=300.0, CUST-C=200.0}`).

### Stream Case 3 — Highest Order by Status
- **Requirement**: Find the highest-amount order for a given status (`PENDING` and `REFUNDED`).
- **Expected Answer**: `PENDING = ORD-05 ($200.00)`, `REFUNDED = NONE`
- **AI Error Found**: Used `.sorted(...).findFirst().get()`, performing an unnecessary $O(n \log n)$ sort and throwing `NoSuchElementException` when no rows match (`REFUNDED`).
- **Corrected Version**:
  ```java
  orders.stream()
        .filter(o -> targetStatus.equals(o.status()))
        .max(Comparator.comparingDouble(OrderRecord::amount))
        .map(o -> String.format("%s ($%.2f)", o.orderId(), o.amount()))
        .orElse("NONE");
  ```
- **Verification**: `PASS` (returns `ORD-05 ($200.00)` and `NONE` without throwing).

---

## Part 2: SQL Reports Validation (`sql-validation-reports.sql`)

**Test Dataset (`ai_sql_validation_lab`)**: 5 customers, 3 categories, 5 products, 5 orders.

### SQL Report 1 — All Customers & Completed Spend
- **Requirement**: List all 5 customers and their total `COMPLETED` spend (`0.00` if none).
- **Expected Row Count & Values**: **5 rows** (`Aarav=620.00`, `Priya=300.00`, `Rohan=0.00`, `Sneha=0.00`, `Vikram=0.00`).
- **AI Error Found**: Used `INNER JOIN orders` + `WHERE o.status = 'COMPLETED'`, returning only **2 rows** and silently dropping customers with pending/cancelled/zero orders.
- **Corrected Version**: `LEFT JOIN orders o ON c.customer_id = o.customer_id AND o.status = 'COMPLETED'` with `COALESCE(SUM(o.amount), 0.00)`.

### SQL Report 2 — Category Product Count & Total Stock
- **Requirement**: Show each category's name, product count, and total stock.
- **Expected Row Count & Values**: **3 rows** (`Electronics: 2 / 35`, `Books: 2 / 70`, `Home Office: 1 / 5`).
- **AI Error Found**: Missing `GROUP BY` columns (`c.category_name`, `p.product_name` in `SELECT` while grouping only by `c.category_id`), violating MySQL 8 `ONLY_FULL_GROUP_BY` (`ERROR 1055`).
- **Corrected Version**: Removed `p.product_name` from `SELECT` and grouped by `(c.category_id, c.category_name)` with `LEFT JOIN products`.

### SQL Report 3 — High-Revenue Completed Categories (`> $500.00`)
- **Requirement**: Find categories whose `COMPLETED` order revenue exceeds `$500.00`.
- **Expected Row Count & Values**: **1 row** (`Electronics = $800.00`; `Books = $120.00` excluded).
- **AI Error Found**: Placed row-level filter `o.status = 'COMPLETED'` inside `HAVING` instead of `WHERE` (fails `ONLY_FULL_GROUP_BY` and delays filtering until after grouping).
- **Corrected Version**: Moved `WHERE o.status = 'COMPLETED'` before `GROUP BY`, keeping only `HAVING SUM(o.amount) > 500.00` after `GROUP BY`.
