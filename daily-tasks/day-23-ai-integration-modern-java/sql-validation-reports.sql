-- ============================================================================
-- DAY 23: AI INTEGRATION (MODERN JAVA + SQL) - SQL VALIDATION LAB
-- Validates 3 AI-generated SQL reports against a known deterministic dataset
-- ============================================================================

DROP DATABASE IF EXISTS ai_sql_validation_lab;
CREATE DATABASE ai_sql_validation_lab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_sql_validation_lab;

-- ----------------------------------------------------------------------------
-- Deterministic Test Dataset (Known Expected Answers)
-- ----------------------------------------------------------------------------
CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    full_name VARCHAR(80) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE categories (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(80) NOT NULL,
    category_id INT NOT NULL,
    stock_qty INT NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
) ENGINE=InnoDB;

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    category_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status ENUM('COMPLETED', 'CANCELLED', 'PENDING') NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
) ENGINE=InnoDB;

-- 5 Customers (Customers 4 & 5 have NO completed orders)
INSERT INTO customers VALUES
(1, 'Aarav Mehta'),
(2, 'Priya Nair'),
(3, 'Rohan Verma'),
(4, 'Sneha Kapoor'),   -- Only has a CANCELLED order
(5, 'Vikram Joshi');   -- Has 0 orders at all

-- 3 Categories
INSERT INTO categories VALUES
(1, 'Electronics'),
(2, 'Books'),
(3, 'Home Office');

-- 5 Products
INSERT INTO products VALUES
(101, 'Monitor', 1, 10),
(102, 'Keyboard', 1, 25),
(103, 'Java Guide', 2, 40),
(104, 'SQL Mastery', 2, 30),
(105, 'Standing Desk', 3, 5);

-- 5 Orders (Known Completed Revenue: Electronics = 800.00, Books = 120.00, Home Office = 0.00)
INSERT INTO orders VALUES
(1001, 1, 1, 500.00, 'COMPLETED'),
(1002, 1, 2, 120.00, 'COMPLETED'),
(1003, 2, 1, 300.00, 'COMPLETED'),
(1004, 3, 3, 450.00, 'PENDING'),
(1005, 4, 1, 600.00, 'CANCELLED');


-- ============================================================================
-- SQL REPORT 1: WRONG JOIN TYPE (INNER JOIN vs LEFT JOIN)
-- Requirement: "List ALL 5 customers and their total COMPLETED spend (0.00 if none)."
-- Known Expected Row Count: 5 rows
-- ============================================================================

-- [AI-GENERATED BUGGY SQL] -> Returns only 2 rows! Drops Rohan, Sneha, Vikram!
-- SELECT c.customer_id, c.full_name, SUM(o.amount) AS completed_spend
-- FROM customers c
-- INNER JOIN orders o ON c.customer_id = o.customer_id
-- WHERE o.status = 'COMPLETED'
-- GROUP BY c.customer_id, c.full_name;

-- [CORRECTED & VERIFIED SQL] -> Returns all 5 customers accurately
-- Expected: Aarav=620.00, Priya=300.00, Rohan=0.00, Sneha=0.00, Vikram=0.00
SELECT
    c.customer_id,
    c.full_name,
    COALESCE(SUM(o.amount), 0.00) AS completed_spend
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
    AND o.status = 'COMPLETED'
GROUP BY c.customer_id, c.full_name
ORDER BY c.customer_id ASC;


-- ============================================================================
-- SQL REPORT 2: MISSING GROUP BY COLUMNS (ONLY_FULL_GROUP_BY VIOLATION)
-- Requirement: "Show each category's name, product count, and total stock."
-- Known Expected Row Count: 3 rows (Electronics: 2/35, Books: 2/70, Home Office: 1/5)
-- ============================================================================

-- [AI-GENERATED BUGGY SQL] -> Fails with Error 1055 (ONLY_FULL_GROUP_BY) because
-- c.category_name and p.product_name are not in GROUP BY!
-- SELECT c.category_id, c.category_name, p.product_name, COUNT(*) AS product_count, SUM(p.stock_qty)
-- FROM categories c
-- JOIN products p ON c.category_id = p.category_id
-- GROUP BY c.category_id;

-- [CORRECTED & VERIFIED SQL] -> All non-aggregated columns included in GROUP BY
SELECT
    c.category_id,
    c.category_name,
    COUNT(p.product_id) AS product_count,
    COALESCE(SUM(p.stock_qty), 0) AS total_stock
FROM categories c
LEFT JOIN products p ON c.category_id = p.category_id
GROUP BY c.category_id, c.category_name
ORDER BY c.category_id ASC;


-- ============================================================================
-- SQL REPORT 3: HAVING vs WHERE MISUSE
-- Requirement: "Find categories whose COMPLETED order revenue exceeds $500.00."
-- Known Expected Row Count: 1 row (Electronics = $800.00; Books = $120.00 excluded)
-- ============================================================================

-- [AI-GENERATED BUGGY SQL] -> Fails/misbehaves: puts row-level filter in HAVING
-- without o.status in GROUP BY (Error 1055), or puts SUM(o.amount) > 500 in WHERE (Error 1111)!
-- SELECT c.category_name, SUM(o.amount) AS completed_revenue
-- FROM categories c
-- JOIN orders o ON c.category_id = o.category_id
-- GROUP BY c.category_id, c.category_name
-- HAVING o.status = 'COMPLETED' AND SUM(o.amount) > 500.00;

-- [CORRECTED & VERIFIED SQL] -> Row filter in WHERE, aggregate filter in HAVING
SELECT
    c.category_name,
    COUNT(o.order_id) AS completed_orders,
    SUM(o.amount) AS completed_revenue
FROM categories c
INNER JOIN orders o ON c.category_id = o.category_id
WHERE o.status = 'COMPLETED'
GROUP BY c.category_id, c.category_name
HAVING SUM(o.amount) > 500.00
ORDER BY completed_revenue DESC;
