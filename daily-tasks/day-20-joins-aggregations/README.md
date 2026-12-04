# Day 20: SQL Joins & Aggregations — E-Commerce Reporting Lab

## Objective
Master relational `JOIN` operations, MySQL `FULL OUTER JOIN` emulation via `UNION`, self joins, aggregation rules (`GROUP BY`), filtering semantics (`WHERE` vs `HAVING`), and `NULL`-aware counting (`COUNT(*)` vs `COUNT(col)`) by solving **10 business reporting questions** on an e-commerce sample database.

---

## Directory Structure

```
day-20-joins-aggregations/
├── ecommerce-setup.sql     # Schema + seed data (categories, suppliers, products, customers, employees, orders, order_items)
├── joins.sql               # 10 reporting queries covering all join types & aggregations
└── README.md               # Concepts, Venn intuition, and query catalog
```

---

## Key Concepts & Venn Intuition

| Join Type | Venn Intuition | Behaviour |
| :--- | :--- | :--- |
| `INNER JOIN` | $A \cap B$ | Returns only rows with matching keys in both tables |
| `LEFT JOIN` | $A$ (plus matches in $B$) | Keeps all left rows; fills unmatched right columns with `NULL` |
| `LEFT JOIN` + `IS NULL` | $A \setminus B$ (Anti-Join) | Finds rows in $A$ with **no** match in $B$ (e.g., customers with no orders) |
| `RIGHT JOIN` | $B$ (plus matches in $A$) | Keeps all right rows; fills unmatched left columns with `NULL` |
| `FULL OUTER JOIN` (MySQL) | $A \cup B$ | Emulated in MySQL via `LEFT JOIN ... UNION RIGHT JOIN ...` |
| `SELF JOIN` | $A \bowtie A$ | Joins a table to itself using aliases (e.g., `employees e` to `employees m`) |

### `WHERE` vs `HAVING`
- **`WHERE`**: Filters individual rows **before** `GROUP BY` and aggregate calculations run. Cannot reference aggregate functions (`SUM`, `AVG`, `COUNT`).
- **`HAVING`**: Filters grouped buckets **after** `GROUP BY` has computed aggregates (e.g., `HAVING AVG(amount) > 200`).

### `COUNT(*)` vs `COUNT(column)`
- **`COUNT(*)`**: Counts every row in the group, even if all columns contain `NULL`.
- **`COUNT(col)`**: Counts only rows where `col IS NOT NULL`.
- **`COUNT(DISTINCT col)`**: Counts unique non-null values.

---

## 10 Reporting Questions Solved (`joins.sql`)

| # | Reporting Question | SQL Pattern Used |
| :---: | :--- | :--- |
| **Q1** | Customers who have never placed an order | `LEFT JOIN orders` + `WHERE o.order_id IS NULL` |
| **Q2** | Total revenue & units sold per category | Multi-table `LEFT JOIN` + `SUM()` + `COALESCE()` + `GROUP BY` |
| **Q3** | Categories with avg order line value $> \$200$ | `WHERE status = 'COMPLETED'` + `GROUP BY` + `HAVING AVG(...) > 200` |
| **Q4** | Employee–Manager reporting hierarchy | `SELF JOIN` (`employees e LEFT JOIN employees m`) |
| **Q5** | Combined directory of products and suppliers | `UNION` with entity type tag |
| **Q6** | Unmatched products & unmatched suppliers | MySQL `FULL OUTER JOIN` emulation (`LEFT JOIN UNION RIGHT JOIN`) |
| **Q7** | Phone & coupon usage completeness | `COUNT(*)` vs `COUNT(col)` vs `COUNT(DISTINCT col)` |
| **Q8** | Full order line-item breakdown | 5-table `INNER JOIN` |
| **Q9** | Dead-stock products never ordered | `LEFT JOIN order_items` + `WHERE oi.order_item_id IS NULL` |
| **Q10** | Top 3 customers by completed lifetime spend | `GROUP BY` + `SUM()` + `ORDER BY DESC LIMIT 3` |

---

## How to Run

```bash
mysql -u root -p < ecommerce-setup.sql
mysql -u root -p < joins.sql
```
