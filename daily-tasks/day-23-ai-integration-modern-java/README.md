# Day 23: AI Integration (Modern Java + SQL)

## Objective
Generate **3 Java Stream pipelines** and **3 SQL reports** from written requirements, audit the AI-generated code for common pitfalls (stream side effects, wrong collectors, unsafe `Optional.get()`, wrong `JOIN` type, missing `GROUP BY` columns, `HAVING` vs `WHERE`), verify every output against a deterministic test dataset with known answers, and log the defects and corrected versions.

---

## Directory Structure

```
day-23-ai-integration-modern-java/
├── src/com/hcl/ai/
│   └── StreamValidationLab.java      # Runnable Java 21 validation suite for 3 Stream pipelines
├── sql-validation-reports.sql        # Deterministic SQL test DB + 3 buggy vs corrected SQL reports
├── AI-VALIDATION-LOG.md              # Detailed audit log (prompt, AI bug, expected vs actual, fix)
└── README.md
```

---

## Summary of Validations

| # | Area | AI Pitfall Caught | Verification |
| :---: | :--- | :--- | :---: |
| **1** | Java Streams | External mutable state in `.peek()` / `.forEach()` | `PASS` |
| **2** | Java Streams | `Collectors.toMap()` missing merge function (`IllegalStateException`) | `PASS` |
| **3** | Java Streams | `.sorted().findFirst().get()` crash on empty stream | `PASS` |
| **4** | SQL Report | `INNER JOIN` dropped customers with 0 completed orders (2 vs 5 rows) | Verified |
| **5** | SQL Report | Missing `GROUP BY` columns (`ERROR 1055 ONLY_FULL_GROUP_BY`) | Verified |
| **6** | SQL Report | Row-level predicate `o.status = 'COMPLETED'` placed in `HAVING` | Verified |

---

## How to Run

### Java Stream Validation Lab
```bash
javac -d bin src/com/hcl/ai/StreamValidationLab.java
java -cp bin com.hcl.ai.StreamValidationLab
```

### SQL Validation Reports
```bash
mysql -u root -p < sql-validation-reports.sql
```
