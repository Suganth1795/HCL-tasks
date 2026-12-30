# Day 39: AI Integration (Security) — Flaw Hunt

## Objective
Audit 3 AI-generated Spring Security configurations, identify all planted security flaws (`permitAll` too broad, CSRF misuse, hard-coded secrets, weak keys, missing expiry, tokens in logs, missing ownership checks), and implement hardened fixes.

## Contents
- [FLAW-HUNT-REPORT.md](FLAW-HUNT-REPORT.md) — Detailed audit of all 3 AI configs and fixes.
- [FixedSecurityConfig.java](FixedSecurityConfig.java) — Hardened `SecurityFilterChain`.
- [FixedJwtProvider.java](FixedJwtProvider.java) — Hardened JWT token provider.
