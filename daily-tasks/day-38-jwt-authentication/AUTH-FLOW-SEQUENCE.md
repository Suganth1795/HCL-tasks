# Day 38: JWT Authentication Flow Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Filter as JwtAuthenticationFilter
    participant Auth as AuthController (/auth/*)
    participant Revoke as TokenRevocationService
    participant API as ProtectedBooksController (/api/v1/books)

    Client->>Auth: POST /auth/login {username, password}
    Auth-->>Client: 200 OK {accessToken (5m), refreshToken (7d)}

    Client->>Filter: GET /api/v1/books (Authorization: Bearer accessToken)
    Filter->>Revoke: isRevoked(accessToken)?
    Revoke-->>Filter: false
    Filter->>API: Valid JWT -> SecurityContext populated
    API-->>Client: 200 OK

    Note over Client,API: Tampered or Expired Access Token
    Client->>Filter: GET /api/v1/books (Bearer tamperedToken)
    Filter-->>Client: 401 Unauthorized

    Note over Client,Auth: Refresh Flow after 5-minute Access Token Expiry
    Client->>Auth: POST /auth/refresh {refreshToken}
    Auth->>Revoke: isRevoked(refreshToken)?
    Revoke-->>Auth: false
    Auth-->>Client: 200 OK {new accessToken (5m)}

    Note over Client,Revoke: Logout & Revocation
    Client->>Auth: POST /auth/logout (Bearer accessToken + refreshToken)
    Auth->>Revoke: revoke(accessToken, refreshToken)
    Auth-->>Client: 200 OK

    Client->>Filter: GET /api/v1/books (Bearer revokedToken)
    Filter->>Revoke: isRevoked(token) -> true
    Filter-->>Client: 401 Unauthorized
```
