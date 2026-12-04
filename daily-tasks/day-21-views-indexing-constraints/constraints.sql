-- ============================================================================
-- DAY 21: VIEWS, INDEXING & CONSTRAINTS
-- Builds upon Day 20's ecommerce_analytics schema
-- ============================================================================

USE ecommerce_analytics;

-- ============================================================================
-- PART 1: ADDING & VERIFYING INTEGRITY CONSTRAINTS
-- ============================================================================

-- 1A. CHECK constraints on products & order_items
ALTER TABLE products
    ADD CONSTRAINT chk_prod_price_positive CHECK (unit_price > 0),
    ADD CONSTRAINT chk_prod_stock_non_neg CHECK (stock_qty >= 0);

ALTER TABLE order_items
    ADD CONSTRAINT chk_item_qty_positive CHECK (quantity > 0),
    ADD CONSTRAINT chk_item_price_non_neg CHECK (unit_price_at_purchase >= 0);

-- 1B. UNIQUE constraint on product_name within a category (composite unique)
ALTER TABLE products
    ADD CONSTRAINT uq_product_name_per_category UNIQUE (category_id, product_name);

-- 1C. DEFAULT & NOT NULL enforcement on orders
ALTER TABLE orders
    MODIFY COLUMN order_date DATE NOT NULL DEFAULT (CURRENT_DATE);

-- ----------------------------------------------------------------------------
-- Negative Tests: Proving each constraint rejects bad data
-- (Run individually or inspect expected SQLSTATE / Error codes)
-- ----------------------------------------------------------------------------

-- TEST 1: Violate CHECK constraint (negative unit_price)
-- Expected Error: ERROR 3819 (HY000): Check constraint 'chk_prod_price_positive' is violated.
-- INSERT INTO products (product_name, category_id, supplier_id, unit_price, stock_qty)
-- VALUES ('Faulty Gadget', 1, 1, -25.00, 10);

-- TEST 2: Violate CHECK constraint (zero or negative order quantity)
-- Expected Error: ERROR 3819 (HY000): Check constraint 'chk_item_qty_positive' is violated.
-- INSERT INTO order_items (order_id, product_id, quantity, unit_price_at_purchase)
-- VALUES (101, 1, 0, 650.00);

-- TEST 3: Violate UNIQUE constraint (duplicate customer email)
-- Expected Error: ERROR 1062 (23000): Duplicate entry 'aarav.mehta@example.com' for key 'customers.email'
-- INSERT INTO customers (full_name, email, phone, city, registered_date)
-- VALUES ('Duplicate Aarav', 'aarav.mehta@example.com', '9999999999', 'Bengaluru', '2026-09-01');

-- TEST 4: Violate NOT NULL constraint (NULL full_name)
-- Expected Error: ERROR 1048 (23000): Column 'full_name' cannot be null
-- INSERT INTO customers (full_name, email, city, registered_date)
-- VALUES (NULL, 'noname@example.com', 'Chennai', '2026-09-01');

-- TEST 5: Violate FOREIGN KEY constraint (non-existent category_id = 999)
-- Expected Error: ERROR 1452 (23000): Cannot add or update a child row: a foreign key constraint fails
-- INSERT INTO products (product_name, category_id, supplier_id, unit_price, stock_qty)
-- VALUES ('Orphan Product', 999, 1, 50.00, 5);


-- ============================================================================
-- PART 2: COMPOSITE INDEX & EXPLAIN BEFORE / AFTER COMPARISON
-- ============================================================================

-- Query under test: Find all COMPLETED orders in a date range for a specific customer
-- STEP 1: EXPLAIN BEFORE adding composite index
EXPLAIN
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'COMPLETED'
  AND order_date BETWEEN '2026-07-01' AND '2026-08-31';

-- STEP 2: Create composite B-Tree index (equality column first, range column second)
CREATE INDEX idx_orders_status_date ON orders (status, order_date);

-- Additional unique & single-column indexes for catalog search
CREATE INDEX idx_products_cat_price ON products (category_id, unit_price);

-- STEP 3: EXPLAIN AFTER adding composite index
EXPLAIN
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'COMPLETED'
  AND order_date BETWEEN '2026-07-01' AND '2026-08-31';


-- ============================================================================
-- PART 3: REPORTING & SECURITY VIEWS
-- ============================================================================

-- 3A. Reporting View: Category Sales Summary (hides join complexity)
CREATE OR REPLACE VIEW vw_category_sales_summary AS
SELECT
    cat.category_id,
    cat.category_name,
    COUNT(DISTINCT o.order_id) AS completed_orders,
    COALESCE(SUM(oi.quantity), 0) AS total_units_sold,
    COALESCE(SUM(oi.quantity * oi.unit_price_at_purchase), 0.00) AS total_revenue
FROM categories cat
LEFT JOIN products p ON cat.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id AND o.status = 'COMPLETED'
GROUP BY cat.category_id, cat.category_name;

-- Query the reporting view
SELECT * FROM vw_category_sales_summary ORDER BY total_revenue DESC;

-- 3B. Security View: Public Customer Order Feed (Masks PII: email and phone)
CREATE OR REPLACE VIEW vw_customer_public_activity AS
SELECT
    c.customer_id,
    c.full_name,
    c.city,
    COUNT(o.order_id) AS total_orders,
    MAX(o.order_date) AS last_order_date
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.full_name, c.city;

-- Query the security view
SELECT * FROM vw_customer_public_activity;


-- ============================================================================
-- PART 4: TESTING CASCADING DELETES (CASCADE vs SET NULL vs RESTRICT)
-- ============================================================================

-- Update foreign keys to demonstrate each referential action explicitly:
-- 4A. ON DELETE CASCADE on order_items -> orders (Deleting an order removes its line items)
ALTER TABLE order_items DROP FOREIGN KEY fk_item_order;
ALTER TABLE order_items
    ADD CONSTRAINT fk_item_order_cascade FOREIGN KEY (order_id)
        REFERENCES orders(order_id) ON DELETE CASCADE;

-- 4B. ON DELETE SET NULL on products -> suppliers (Deleting a supplier keeps product, sets supplier_id = NULL)
ALTER TABLE products DROP FOREIGN KEY fk_prod_supplier;
ALTER TABLE products
    ADD CONSTRAINT fk_prod_supplier_setnull FOREIGN KEY (supplier_id)
        REFERENCES suppliers(supplier_id) ON DELETE SET NULL;

-- 4C. ON DELETE RESTRICT on orders -> customers (Cannot delete a customer who still has orders)
ALTER TABLE orders DROP FOREIGN KEY fk_order_customer;
ALTER TABLE orders
    ADD CONSTRAINT fk_order_customer_restrict FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE RESTRICT;

-- Verification Scenarios (Wrapped in a safe rollback transaction so seed data stays intact)
START TRANSACTION;

-- Test ON DELETE CASCADE: Deleting order 106 automatically removes its order_items
SELECT COUNT(*) AS items_before_delete FROM order_items WHERE order_id = 106;
DELETE FROM orders WHERE order_id = 106;
SELECT COUNT(*) AS items_after_cascade_delete FROM order_items WHERE order_id = 106;

-- Test ON DELETE SET NULL: Deleting supplier 3 sets supplier_id = NULL on Books products
DELETE FROM suppliers WHERE supplier_id = 3;
SELECT product_id, product_name, supplier_id FROM products WHERE product_id IN (6, 7);

-- Test ON DELETE RESTRICT: Attempting to delete customer 1 (who has orders) fails with Error 1451
-- Expected Error: ERROR 1451 (23000): Cannot delete or update a parent row: a foreign key constraint fails
-- DELETE FROM customers WHERE customer_id = 1;

ROLLBACK;
