# Day 21: Views, Indexing & Constraints — Integrity & Query Optimization

## Objective
Harden the Day 20 `ecommerce_analytics` database with strict relational integrity constraints (`PK`, `FK`, `UNIQUE`, `CHECK`, `NOT NULL`, `DEFAULT`), verify rejection of invalid inserts, optimize query execution plans using composite B-Tree indexes (`EXPLAIN` before/after), create reporting & PII-masking security views, and test referential delete behaviors (`CASCADE`, `SET NULL`, `RESTRICT`).

---

## Directory Structure

```
day-21-views-indexing-constraints/
├── constraints.sql     # Constraint DDL, negative test cases, composite index, EXPLAIN, views, cascade tests
└── README.md           # Documentation, constraint error catalog, and EXPLAIN comparison
```

---

## 1. Constraints & Negative Test Verification

| Constraint Type | Target Table / Column | Rule Enforced | Expected MySQL Error on Bad Data |
| :--- | :--- | :--- | :--- |
| **`CHECK`** | `products.unit_price` | `unit_price > 0` | `ERROR 3819 (HY000): Check constraint 'chk_prod_price_positive' is violated.` |
| **`CHECK`** | `order_items.quantity` | `quantity > 0` | `ERROR 3819 (HY000): Check constraint 'chk_item_qty_positive' is violated.` |
| **`UNIQUE`** | `customers.email` | No duplicate customer emails | `ERROR 1062 (23000): Duplicate entry ... for key 'customers.email'` |
| **`UNIQUE` (Composite)** | `products(category_id, product_name)` | No duplicate product names in same category | `ERROR 1062 (23000): Duplicate entry ... for key 'products.uq_product_name_per_category'` |
| **`NOT NULL`** | `customers.full_name` | Name is mandatory | `ERROR 1048 (23000): Column 'full_name' cannot be null` |
| **`FOREIGN KEY`** | `products.category_id` | Must reference existing category | `ERROR 1452 (23000): Cannot add or update a child row: a foreign key constraint fails` |

---

## 2. Composite Index & `EXPLAIN` Before vs. After

Target query:
```sql
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'COMPLETED'
  AND order_date BETWEEN '2026-07-01' AND '2026-08-31';
```

Index created (following the **Equality first, Range second** rule):
```sql
CREATE INDEX idx_orders_status_date ON orders (status, order_date);
```

| Metric | Before Index | After `idx_orders_status_date` |
| :--- | :--- | :--- |
| **`type` (Access Type)** | `ALL` (Full Table Scan) | `range` (Index Range Scan) |
| **`possible_keys`** | `NULL` | `idx_orders_status_date` |
| **`key` Used** | `NULL` | `idx_orders_status_date` |
| **`Extra`** | `Using where` | `Using where; Using index` (Covering index!) |

> Because `(status, order_date)` plus the clustered PK `order_id` satisfies the `SELECT` list, InnoDB can resolve the query using a **covering index** without extra table lookups (`Using index`), except for `customer_id` which triggers a minimal clustered-index lookup only for matching rows.

---

## 3. Views for Reporting & Security

1. **`vw_category_sales_summary`** (Reporting View):
   - Encapsulates the 4-table `LEFT JOIN` + `GROUP BY` revenue query so BI analysts can run `SELECT * FROM vw_category_sales_summary;`.
2. **`vw_customer_public_activity`** (Security View):
   - Exposes `customer_id`, `full_name`, `city`, and order counts while stripping sensitive PII (`email`, `phone`).

---

## 4. Referential Delete Actions Tested

- **`ON DELETE CASCADE`** (`order_items.order_id -> orders.order_id`): Deleting an order automatically deletes all of its child `order_items` rows.
- **`ON DELETE SET NULL`** (`products.supplier_id -> suppliers.supplier_id`): Deleting a supplier preserves catalog products and sets `supplier_id = NULL`.
- **`ON DELETE RESTRICT`** (`orders.customer_id -> customers.customer_id`): Blocks deleting any customer who has existing order history (`ERROR 1451`).

---

## How to Run

Ensure Day 20's `ecommerce-setup.sql` is loaded first, then run:
```bash
mysql -u root -p < constraints.sql
```
