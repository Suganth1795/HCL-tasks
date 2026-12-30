# Day 39: AI Security Flaw Hunt Report

## Objective
Audit **3 AI-generated Spring Security configurations** for planted security vulnerabilities (`permitAll` too broad, unnecessary CSRF disable, hard-coded secrets, weak keys, missing JWT expiry, tokens in logs, missing ownership checks / IDOR), document every flaw, and provide hardened fixes.

---

## Config 1: AI-Generated `SecurityFilterChain`

### Flaws Identified
1. **`permitAll()` too broad**: `.requestMatchers("/api/**").permitAll()` accidentally exposes admin and private endpoints without authentication.
2. **CSRF disabled on stateful session auth**: `csrf.disable()` used without `SessionCreationPolicy.STATELESS` (if cookies/sessions are used, disabling CSRF opens CSRF attacks).
3. **Weak `PasswordEncoder`**: Used `NoOpPasswordEncoder` (plaintext passwords) instead of `BCryptPasswordEncoder`.
4. **Verbose default error / missing 401/403 handlers**: Leaks internal paths/status details.

### Fixed Implementation
- Restrict `permitAll()` strictly to `/auth/login`, `/auth/refresh`, and `/actuator/health`.
- Enforce `SessionCreationPolicy.STATELESS` when using JWT (and keep CSRF enabled for browser session apps).
- Enforce `BCryptPasswordEncoder` and role-based rules (`hasRole("ADMIN")`, `hasAnyRole("USER", "ADMIN")`).
- Return sanitized `401`/`403` JSON responses.

---

## Config 2: AI-Generated `JwtTokenProvider`

### Flaws Identified
1. **Hard-coded JWT secret**: `"my-secret-key"` embedded in Java source code instead of `${JWT_SECRET}` environment configuration.
2. **Weak signing key**: Key shorter than 256 bits (`32` bytes), vulnerable to brute-force cracking and rejected by JJWT `0.12+`.
3. **Missing token expiration (`exp`)**: No `.expiration(...)` claim set, creating immortal tokens that never expire.
4. **Tokens logged in plaintext**: `logger.info("Generated token: {}", token)` leaks active credentials into log aggregators.

### Fixed Implementation
- Inject secret via `@Value("${app.jwt.secret}")` backed by environment variable.
- Enforce minimum 256-bit key (`Keys.hmacShaKeyFor(...)`).
- Set short-lived access token expiry (`300_000 ms` / 5 minutes).
- Never log raw JWT strings (log only username/subject and masked token ID).

---

## Config 3: AI-Generated `OrderController` (Authorization & Ownership)

### Flaws Identified
1. **Missing ownership check (IDOR / BOLA)**: `GET /api/v1/orders/{id}` fetches any order by ID without checking whether `order.getOwnerUsername()` matches `authentication.getName()` (or `ROLE_ADMIN`).
2. **Missing `@PreAuthorize` on admin endpoint**: `DELETE /api/v1/orders/{id}` lacks `@PreAuthorize("hasRole('ADMIN')")`.

### Fixed Implementation
- Check `order.getOwnerUsername().equals(authentication.getName()) || isAdmin(authentication)` before returning resource; otherwise return `403 Forbidden`.
- Annotate privileged endpoints with `@PreAuthorize("hasRole('ADMIN')")`.
