-- ============================================================================
-- DAY 20: JOINS & AGGREGATIONS - E-COMMERCE SAMPLE DATABASE SETUP
-- Database: ecommerce_analytics
-- ============================================================================

DROP DATABASE IF EXISTS ecommerce_analytics;
CREATE DATABASE ecommerce_analytics CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecommerce_analytics;

-- ----------------------------------------------------------------------------
-- 1. Categories
-- ----------------------------------------------------------------------------
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL UNIQUE,
    description VARCHAR(200)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Suppliers
-- ----------------------------------------------------------------------------
CREATE TABLE suppliers (
    supplier_id INT AUTO_INCREMENT PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL,
    contact_email VARCHAR(120),
    country VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Products
-- ----------------------------------------------------------------------------
CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    supplier_id INT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    stock_qty INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_prod_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT fk_prod_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Customers
-- ----------------------------------------------------------------------------
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(25) NULL,
    city VARCHAR(60) NOT NULL,
    registered_date DATE NOT NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Employees (Self-referencing manager_id for Self Join)
-- ----------------------------------------------------------------------------
CREATE TABLE employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(60) NOT NULL,
    manager_id INT NULL,
    CONSTRAINT fk_emp_mgr FOREIGN KEY (manager_id) REFERENCES employees(employee_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. Orders
-- ----------------------------------------------------------------------------
CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    status ENUM('COMPLETED', 'PENDING', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    coupon_code VARCHAR(30) NULL,
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. Order Items
-- ----------------------------------------------------------------------------
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price_at_purchase DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

-- ============================================================================
-- SEED DATA
-- ============================================================================

INSERT INTO categories (category_id, category_name, description) VALUES
(1, 'Electronics', 'Laptops, monitors, audio, and accessories'),
(2, 'Home Office', 'Ergonomic desks, chairs, and lighting'),
(3, 'Books', 'Technical manuals and engineering literature'),
(4, 'Apparel', 'Corporate branded merchandise and wearables');

INSERT INTO suppliers (supplier_id, supplier_name, contact_email, country) VALUES
(1, 'Apex Tech Distributors', 'orders@apextech.com', 'USA'),
(2, 'Nordic Workspace Co.', 'sales@nordicwork.se', 'Sweden'),
(3, 'O''Reilly Academic Press', 'supply@oreillypress.com', 'UK'),
(4, 'Dormant Partner Imports', 'info@dormantpartner.com', 'Germany'); -- Supplier with no products yet

INSERT INTO products (product_id, product_name, category_id, supplier_id, unit_price, stock_qty) VALUES
(1, 'UltraWide 34" Monitor', 1, 1, 650.00, 18),
(2, 'Mechanical Keyboard Pro', 1, 1, 145.00, 45),
(3, 'Noise-Cancelling Headphones', 1, 1, 290.00, 25),
(4, 'Standing Desk Frame', 2, 2, 480.00, 12),
(5, 'Ergonomic Mesh Chair', 2, 2, 360.00, 20),
(6, 'Designing Data-Intensive Apps', 3, 3, 52.00, 80),
(7, 'Effective Java 3rd Ed', 3, 3, 48.00, 65),
(8, 'HCL Branded Hoodie', 4, NULL, 42.00, 100); -- Product with NULL supplier & no orders yet

INSERT INTO customers (customer_id, full_name, email, phone, city, registered_date) VALUES
(1, 'Aarav Mehta', 'aarav.mehta@example.com', '9876501111', 'Bengaluru', '2026-01-10'),
(2, 'Priya Nair', 'priya.nair@example.com', '9876502222', 'Chennai', '2026-02-14'),
(3, 'Rohan Verma', 'rohan.verma@example.com', NULL, 'Hyderabad', '2026-03-05'),
(4, 'Sneha Kapoor', 'sneha.kapoor@example.com', '9876504444', 'Pune', '2026-04-20'),
(5, 'Vikram Joshi', 'vikram.joshi@example.com', NULL, 'Mumbai', '2026-05-11'),     -- No orders
(6, 'Divya Iyer', 'divya.iyer@example.com', '9876506666', 'Delhi', '2026-06-02');   -- No orders

INSERT INTO employees (employee_id, full_name, role, manager_id) VALUES
(1, 'Rajeshwari Rao', 'VP of E-Commerce', NULL),
(2, 'Karthik Subramanian', 'Operations Manager', 1),
(3, 'Meera Krishnan', 'Catalog Lead', 1),
(4, 'Siddharth Patel', 'Fulfillment Specialist', 2),
(5, 'Neha Gupta', 'Customer Support Rep', 2),
(6, 'Arjun Das', 'Inventory Analyst', 3);

INSERT INTO orders (order_id, customer_id, order_date, status, coupon_code) VALUES
(101, 1, '2026-07-01', 'COMPLETED', 'WELCOME10'),
(102, 1, '2026-07-15', 'COMPLETED', NULL),
(103, 2, '2026-07-18', 'COMPLETED', 'TECH50'),
(104, 3, '2026-08-02', 'COMPLETED', NULL),
(105, 4, '2026-08-10', 'PENDING', NULL),
(106, 2, '2026-08-19', 'CANCELLED', 'SAVE20');

INSERT INTO order_items (order_id, product_id, quantity, unit_price_at_purchase) VALUES
-- Order 101 (Aarav - COMPLETED)
(101, 1, 1, 650.00),
(101, 2, 1, 145.00),
-- Order 102 (Aarav - COMPLETED)
(102, 4, 1, 480.00),
(102, 6, 2, 52.00),
-- Order 103 (Priya - COMPLETED)
(103, 3, 2, 290.00),
(103, 5, 1, 360.00),
-- Order 104 (Rohan - COMPLETED)
(104, 6, 1, 52.00),
(104, 7, 1, 48.00),
-- Order 105 (Sneha - PENDING)
(105, 2, 2, 145.00),
-- Order 106 (Priya - CANCELLED)
(106, 1, 1, 650.00);
