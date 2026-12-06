-- ============================================================================
-- DAY 22: TRANSACTIONS - BANK TRANSFER LAB & CONCURRENCY LOCKING
-- Database: bank_transactions_lab
-- ============================================================================

DROP DATABASE IF EXISTS bank_transactions_lab;
CREATE DATABASE bank_transactions_lab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bank_transactions_lab;

-- ----------------------------------------------------------------------------
-- Schema Setup: accounts & transfer_audit_log
-- ----------------------------------------------------------------------------
CREATE TABLE accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    holder_name VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_balance_non_negative CHECK (balance >= 0.00)
) ENGINE=InnoDB;

CREATE TABLE transfer_audit_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    from_account_id INT NOT NULL,
    to_account_id INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status ENUM('SUCCESS', 'FAILED_ROLLED_BACK') NOT NULL,
    remarks VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

INSERT INTO accounts (account_id, account_number, holder_name, balance) VALUES
(1, 'ACC-1001', 'Aarav Mehta', 10000.00),
(2, 'ACC-1002', 'Priya Nair', 5000.00),
(3, 'ACC-1003', 'Rohan Verma', 1500.00);

SELECT * FROM accounts;

-- ============================================================================
-- LAB 1: SUCCESSFUL ATOMIC BANK TRANSFER WITH COMMIT
-- Transfer $2,000.00 from Aarav (ACC-1001) to Priya (ACC-1002)
-- ============================================================================
START TRANSACTION;

UPDATE accounts
SET balance = balance - 2000.00
WHERE account_id = 1;

UPDATE accounts
SET balance = balance + 2000.00
WHERE account_id = 2;

INSERT INTO transfer_audit_log (from_account_id, to_account_id, amount, status, remarks)
VALUES (1, 2, 2000.00, 'SUCCESS', 'Standard atomic transfer');

COMMIT;

-- Verify post-commit balances: Aarav = 8000.00, Priya = 7000.00
SELECT account_id, account_number, holder_name, balance FROM accounts;


-- ============================================================================
-- LAB 2: FORCED FAILURE WITH ROLLBACK (ATOMICITY CHECK)
-- Attempt to transfer $5,000.00 from Rohan (ACC-1003, balance = $1,500.00)
-- to Aarav (ACC-1001). Debit fails CHECK (balance >= 0) -> ROLLBACK entire unit.
-- ============================================================================
START TRANSACTION;

-- Step 1: Credit Aarav first (succeeds temporarily inside transaction)
UPDATE accounts
SET balance = balance + 5000.00
WHERE account_id = 1;

-- Step 2: Debit Rohan (FORCED FAILURE: violates chk_balance_non_negative!)
-- ERROR 3819 (HY000): Check constraint 'chk_balance_non_negative' is violated.
-- Because Step 2 fails, application/script issues ROLLBACK so Step 1 is undone!
-- UPDATE accounts SET balance = balance - 5000.00 WHERE account_id = 3;

ROLLBACK;

-- Verify data is completely unchanged: Aarav = 8000.00, Rohan = 1500.00
SELECT account_id, account_number, holder_name, balance FROM accounts;


-- ============================================================================
-- LAB 3: SAVEPOINT & PARTIAL ROLLBACK DEMONSTRATION
-- ============================================================================
START TRANSACTION;

-- Transfer #1: $500 from Aarav (1) to Rohan (3)
UPDATE accounts SET balance = balance - 500.00 WHERE account_id = 1;
UPDATE accounts SET balance = balance + 500.00 WHERE account_id = 3;
SAVEPOINT sp_after_first_transfer;

-- Transfer #2: $1,000 from Priya (2) to Rohan (3) (Suppose we decide to cancel #2)
UPDATE accounts SET balance = balance - 1000.00 WHERE account_id = 2;
UPDATE accounts SET balance = balance + 1000.00 WHERE account_id = 3;

-- Undo only Transfer #2 while keeping Transfer #1 intact
ROLLBACK TO SAVEPOINT sp_after_first_transfer;

COMMIT;

-- Verify: Aarav = 7500.00, Priya = 7000.00 (unchanged), Rohan = 2000.00
SELECT account_id, account_number, holder_name, balance FROM accounts;


-- ============================================================================
-- LAB 4: TWO-SESSION LOST UPDATE ANOMALY & FIX WITH SELECT ... FOR UPDATE
-- Instructions: Open TWO separate MySQL CLI/Workbench sessions (Session A & B)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- PART 4A: LOST UPDATE DEMONSTRATION (Without Locking)
-- Current balance of ACC-1001 (Aarav) = 7500.00
-- Goal: Session A deposits +1000.00, Session B deposits +500.00.
-- Expected final balance = 9000.00. Lost Update produces 8000.00 or 8500.00!
-- ----------------------------------------------------------------------------
/*
-- [SESSION A]                                  -- [SESSION B]
START TRANSACTION;                              START TRANSACTION;
SELECT balance FROM accounts                    -- Reads 7500.00
WHERE account_id = 1;
                                                SELECT balance FROM accounts  -- Also reads 7500.00!
                                                WHERE account_id = 1;
-- App computes 7500 + 1000 = 8500
UPDATE accounts SET balance = 8500.00
WHERE account_id = 1;
COMMIT;
                                                -- App computes 7500 + 500 = 8000 (Stale read!)
                                                UPDATE accounts SET balance = 8000.00
                                                WHERE account_id = 1;
                                                COMMIT;
-- RESULT: Balance is 8000.00! Session A's +1000.00 deposit was LOST!
*/

-- ----------------------------------------------------------------------------
-- PART 4B: PREVENTING LOST UPDATE WITH PESSIMISTIC LOCKING (SELECT ... FOR UPDATE)
-- ----------------------------------------------------------------------------
/*
-- [SESSION A]                                  -- [SESSION B]
START TRANSACTION;                              START TRANSACTION;
SELECT balance FROM accounts
WHERE account_id = 1 FOR UPDATE;
-- Acquires exclusive row lock on account_id = 1 (reads 8000.00)

                                                SELECT balance FROM accounts
                                                WHERE account_id = 1 FOR UPDATE;
                                                -- BLOCKS! Waits until Session A commits/rolls back.

UPDATE accounts
SET balance = balance + 1000.00
WHERE account_id = 1;
COMMIT;
-- Lock released!
                                                -- Session B unblocks and reads fresh committed 9000.00!
                                                UPDATE accounts
                                                SET balance = balance + 500.00
                                                WHERE account_id = 1;
                                                COMMIT;
-- RESULT: Balance is 9500.00! Both deposits preserved with zero lost updates.
*/

-- ============================================================================
-- LAB 5: INSPECTING TRANSACTION ISOLATION LEVELS
-- ============================================================================
SELECT @@transaction_isolation AS current_session_isolation;
-- Standard MySQL InnoDB default: REPEATABLE-READ
-- Other levels: READ-UNCOMMITTED, READ-COMMITTED, SERIALIZABLE
