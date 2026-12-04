-- ============================================================================
-- DAY 20: JOINS & AGGREGATIONS - 10 E-COMMERCE REPORTING QUESTIONS
-- Database: ecommerce_analytics
-- ============================================================================

USE ecommerce_analytics;

-- ----------------------------------------------------------------------------
-- Q1: Customers with no orders (Anti-Join pattern: LEFT JOIN + IS NULL)
-- Intuition: Take all rows from Customers (left circle) and exclude any match
--            in Orders (intersection), leaving only non-ordering customers.
-- ----------------------------------------------------------------------------
SELECT
    c.customer_id,
    c.full_name,
    c.email,
    c.city,
    c.registered_date
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.registered_date ASC;

-- ----------------------------------------------------------------------------
-- Q2: Total revenue and units sold per product category (COMPLETED orders only)
-- Demonstrates: Multi-table INNER JOIN vs LEFT JOIN + SUM aggregation + GROUP BY
-- ----------------------------------------------------------------------------
SELECT
    cat.category_name,
    COUNT(DISTINCT o.order_id) AS completed_orders,
    COALESCE(SUM(oi.quantity), 0) AS total_units_sold,
    COALESCE(SUM(oi.quantity * oi.unit_price_at_purchase), 0.00) AS total_revenue
FROM categories cat
LEFT JOIN products p ON cat.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id AND o.status = 'COMPLETED'
GROUP BY cat.category_id, cat.category_name
ORDER BY total_revenue DESC;

-- ----------------------------------------------------------------------------
-- Q3: Categories with average order line-item value > $200 (WHERE vs HAVING)
-- Demonstrates: WHERE filters individual rows BEFORE grouping;
--               HAVING filters aggregated groups AFTER GROUP BY.
-- ----------------------------------------------------------------------------
SELECT
    cat.category_name,
    COUNT(oi.order_item_id) AS item_lines,
    ROUND(AVG(oi.quantity * oi.unit_price_at_purchase), 2) AS avg_line_value
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status = 'COMPLETED'
GROUP BY cat.category_id, cat.category_name
HAVING AVG(oi.quantity * oi.unit_price_at_purchase) > 200.00
ORDER BY avg_line_value DESC;

-- ----------------------------------------------------------------------------
-- Q4: Employee-Manager reporting hierarchy (SELF JOIN)
-- Demonstrates: Joining a table to itself using distinct aliases (e vs m)
-- ----------------------------------------------------------------------------
SELECT
    e.employee_id,
    e.full_name AS employee_name,
    e.role AS employee_role,
    COALESCE(m.full_name, 'Top Executive (No Manager)') AS manager_name,
    COALESCE(m.role, '-') AS manager_role
FROM employees e
LEFT JOIN employees m ON e.manager_id = m.employee_id
ORDER BY e.manager_id IS NOT NULL, m.full_name, e.full_name;

-- ----------------------------------------------------------------------------
-- Q5: Full combined directory of Products and Suppliers (UNION)
-- Demonstrates: Stacking compatible result sets with a source tag column
-- ----------------------------------------------------------------------------
SELECT
    'PRODUCT' AS entity_type,
    product_name AS entity_name,
    CONCAT('$', unit_price) AS detail
FROM products
UNION
SELECT
    'SUPPLIER' AS entity_type,
    supplier_name AS entity_name,
    country AS detail
FROM suppliers
ORDER BY entity_type, entity_name;

-- ----------------------------------------------------------------------------
-- Q6: Emulate FULL OUTER JOIN between Products and Suppliers in MySQL
-- Note: MySQL has no native FULL OUTER JOIN keyword, so we combine
--       LEFT JOIN UNION RIGHT JOIN to show unmatched products AND unmatched suppliers.
-- ----------------------------------------------------------------------------
SELECT
    p.product_id,
    p.product_name,
    s.supplier_id,
    s.supplier_name
FROM products p
LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id
UNION
SELECT
    p.product_id,
    p.product_name,
    s.supplier_id,
    s.supplier_name
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id
ORDER BY product_id, supplier_id;

-- ----------------------------------------------------------------------------
-- Q7: COUNT(*) vs COUNT(col) vs COUNT(DISTINCT col) comparison
-- Demonstrates: COUNT(*) counts all rows including NULLs;
--               COUNT(col) skips NULL values in that column.
-- ----------------------------------------------------------------------------
SELECT
    COUNT(*) AS total_customers,
    COUNT(phone) AS customers_with_phone,
    COUNT(*) - COUNT(phone) AS customers_missing_phone,
    COUNT(DISTINCT city) AS unique_cities
FROM customers;

SELECT
    COUNT(*) AS total_orders,
    COUNT(coupon_code) AS orders_with_coupon,
    COUNT(DISTINCT coupon_code) AS unique_coupons_used
FROM orders;

-- ----------------------------------------------------------------------------
-- Q8: Detailed Order Line-Item Report (Multi-table INNER JOIN)
-- Demonstrates: Resolving foreign keys across Orders, Customers, Items, Products
-- ----------------------------------------------------------------------------
SELECT
    o.order_id,
    o.order_date,
    o.status,
    c.full_name AS customer_name,
    p.product_name,
    cat.category_name,
    oi.quantity,
    oi.unit_price_at_purchase,
    (oi.quantity * oi.unit_price_at_purchase) AS line_total
FROM orders o
INNER JOIN customers c ON o.customer_id = c.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
INNER JOIN products p ON oi.product_id = p.product_id
INNER JOIN categories cat ON p.category_id = cat.category_id
ORDER BY o.order_id ASC, line_total DESC;

-- ----------------------------------------------------------------------------
-- Q9: Products that have never been ordered (LEFT JOIN + IS NULL)
-- Demonstrates: Identifying dead-stock / zero-demand catalog items
-- ----------------------------------------------------------------------------
SELECT
    p.product_id,
    p.product_name,
    cat.category_name,
    p.unit_price,
    p.stock_qty
FROM products p
INNER JOIN categories cat ON p.category_id = cat.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL;

-- ----------------------------------------------------------------------------
-- Q10: Top Customers by Total Completed Spend (Aggregations + Sorting + LIMIT)
-- Demonstrates: Grouping by customer, counting distinct orders, summing spend
-- ----------------------------------------------------------------------------
SELECT
    c.customer_id,
    c.full_name,
    c.city,
    COUNT(DISTINCT o.order_id) AS completed_orders,
    SUM(oi.quantity * oi.unit_price_at_purchase) AS lifetime_spend,
    ROUND(SUM(oi.quantity * oi.unit_price_at_purchase) / COUNT(DISTINCT o.order_id), 2) AS avg_order_value
FROM customers c
INNER JOIN orders o ON c.customer_id = o.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.customer_id, c.full_name, c.city
ORDER BY lifetime_spend DESC
LIMIT 3;
