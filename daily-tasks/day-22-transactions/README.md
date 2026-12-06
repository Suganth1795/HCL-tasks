# Day 22: Transactions — Bank Transfer Lab & Concurrency Control

## Objective
Master **ACID** transaction properties (`Atomicity`, `Consistency`, `Isolation`, `Durability`), `START TRANSACTION` / `COMMIT` / `ROLLBACK`, `SAVEPOINT`, isolation levels, and preventing concurrent **Lost Update** anomalies using pessimistic row locking (`SELECT ... FOR UPDATE`).

---

## Directory Structure

```
day-22-transactions/
├── transactions.sql    # Bank Transfer Lab: COMMIT, forced ROLLBACK, SAVEPOINT, two-session Lost Update & FOR UPDATE fix
└── README.md           # ACID breakdown, isolation levels matrix, and two-session walkthrough
```

---

## ACID Properties & Lab Coverage

| Property | Meaning | How Demonstrated in `transactions.sql` |
| :--- | :--- | :--- |
| **Atomicity** | All-or-nothing execution | **Lab 1 & 2**: Transfer debits & credits succeed together (`COMMIT`) or revert completely (`ROLLBACK`) on `CHECK` failure |
| **Consistency** | Database moves from one valid state to another | `chk_balance_non_negative` (`balance >= 0`) rejects overdrafts |
| **Isolation** | Concurrent transactions don't corrupt each other | **Lab 4**: Two-session Lost Update reproduced and fixed with `SELECT ... FOR UPDATE` |
| **Durability** | Committed changes survive crashes | InnoDB redo logs persist committed balances |

---

## Two-Session Walkthrough: Lost Update vs. `SELECT ... FOR UPDATE`

### 1. Lost Update Anomaly (Without Locking)
Starting balance for `ACC-1001`: **$7,500.00**. Session A wants to deposit **+\$1,000**, Session B wants to deposit **+\$500** (Expected: **\$9,000.00**).

| Step | Session A | Session B | Balance in DB |
| :---: | :--- | :--- | :---: |
| 1 | `START TRANSACTION;` | `START TRANSACTION;` | `$7,500.00` |
| 2 | `SELECT balance ...` $\to$ reads `7500.00` | — | `$7,500.00` |
| 3 | — | `SELECT balance ...` $\to$ reads `7500.00` | `$7,500.00` |
| 4 | `UPDATE ... SET balance = 8500.00; COMMIT;` | — | `$8,500.00` |
| 5 | — | `UPDATE ... SET balance = 8000.00; COMMIT;` | **`$8,000.00`** ❌ |

> **Result**: Session A's `$1,000` deposit was silently overwritten!

### 2. Fix with Pessimistic Locking (`SELECT ... FOR UPDATE`)

| Step | Session A | Session B | Lock State |
| :---: | :--- | :--- | :--- |
| 1 | `START TRANSACTION;` | `START TRANSACTION;` | Unlocked |
| 2 | `SELECT balance ... FOR UPDATE;` $\to$ reads `8000.00` | — | **Locked by Session A** |
| 3 | — | `SELECT balance ... FOR UPDATE;` | **Blocked (waiting)** |
| 4 | `UPDATE ... SET balance = balance + 1000; COMMIT;` | *(still waiting)* | **Released** |
| 5 | — | *(unblocks, reads `9000.00`)* `UPDATE ... + 500; COMMIT;` | **`$9,500.00`** ✅ |

---

## Isolation Levels & Read Phenomena

| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read |
| :--- | :---: | :---: | :---: |
| `READ UNCOMMITTED` | Possible | Possible | Possible |
| `READ COMMITTED` | Prevented | Possible | Possible |
| `REPEATABLE READ` *(MySQL Default)* | Prevented | Prevented | Prevented (via Next-Key Locks) |
| `SERIALIZABLE` | Prevented | Prevented | Prevented |

---

## How to Run

```bash
mysql -u root -p < transactions.sql
```
> For **Lab 4**, open two terminal/Workbench sessions and run Session A and Session B blocks side-by-side.
