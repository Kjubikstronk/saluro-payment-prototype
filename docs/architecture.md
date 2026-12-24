# Architecture

```mermaid
flowchart LR
    Browser -->|static files| nginx
    Browser -->|JSON and JWT| Backend[Spring Boot]
    Backend --> MariaDB
```

The backend is split into controllers (HTTP), services (rules and transactions) and repositories (database).

## Database

```mermaid
erDiagram
    USERS ||--o{ TRANSACTIONS : "sends or receives"
    USERS ||--o{ CODES : "creates or uses"
    USERS {
        bigint id PK
        varchar username
        varchar password_hash
        decimal balance
        boolean is_admin
        boolean is_active
    }
    TRANSACTIONS {
        bigint id PK
        bigint sender_id FK
        bigint recipient_id FK
        decimal amount
        varchar transaction_type
        varchar metadata
        timestamp created_at
    }
    CODES {
        bigint id PK
        varchar code
        varchar type
        decimal original_amount
        decimal remaining_amount
        bigint created_by FK
        bigint created_for FK
        boolean is_active
    }
```

Flyway creates the tables when the backend starts. The SQL is in `backend/src/main/resources/db/migration`.

## API

| Method | Path | Who |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | everyone |
| GET | `/api/user/me`, `/api/user/transactions?limit=10` | users |
| POST | `/api/transactions/transfer` | users |
| POST | `/api/codes/deposit/redeem`, `/api/codes/withdraw/generate` | users |
| GET | `/api/codes/withdraw` | users |
| POST | `/api/admin/codes/deposit/generate`, `/api/admin/codes/withdraw/redeem` | admins |
| GET | `/api/admin/codes/deposit` | admins |

## Security decisions

- **Secrets** come from the environment. The backend doesn't start without a database password and a JWT secret, and it creates no admin without a password for one.
- **CORS** allows only the origins in `SALURO_CORS_ALLOWED_ORIGINS`.
- **Text from other users**, such as transfer notes, is inserted into the page as text and never as HTML.
- **Amounts** have at most two decimals, so rounding can't create or lose credits.
- **Ports** are bound to `127.0.0.1`, and the database has none.

## Known limits

- The JWT is kept in `sessionStorage`. An `HttpOnly` cookie would protect it better if a script ever got into the page.
- A token stays valid until it expires (one hour by default), also after logging out.
- There is no limit on login attempts.
- There is no HTTPS in this setup. A real deployment needs a reverse proxy with TLS in front.
