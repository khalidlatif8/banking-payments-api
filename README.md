# Banking Payments API

Account, deposit, withdrawal and transfer service with a **double-entry ledger**, built with **Java 21, Spring Boot 3.3, PostgreSQL, Flyway and Docker Compose**.

> Portfolio demo, not a real bank: no KYC/AML checks, no payment rails (SEPA etc.), single currency per account with no FX conversion, demo API-key security instead of OAuth2/JWT + per-customer authorisation, and balances are stored on the account row (the ledger is the audit trail). See *Limitations & roadmap*.

## Architecture

```mermaid
flowchart LR
  Client -->|X-API-Key| API[Spring Boot REST API]
  API --> SVC[BankingService @Transactional]
  SVC --> ACC[(accounts<br/>balance + @Version)]
  SVC --> TX[(payment_transactions<br/>idempotency_key UNIQUE)]
  SVC --> LED[(ledger_entries<br/>DEBIT / CREDIT)]
```

A transfer runs in **one database transaction**: check funds → debit source → credit destination → write one DEBIT and one CREDIT ledger entry of equal amount. Any failure rolls everything back, so money is never created or lost mid-transfer.

## Key design decisions

- **Money is `BigDecimal` (scale 2)**, never `double`.
- **Idempotency:** transfers require an `Idempotency-Key` header, stored with a unique constraint. A client retry with the same key and details returns the original transaction instead of double-charging; the same key with different details is `409`.
- **No negative balances:** insufficient funds → `422`, transaction rolled back, balance unchanged.
- **Optimistic locking:** `@Version` on accounts; a concurrent update surfaces as `409` rather than silently overwriting.
- **Double-entry ledger:** every movement writes balanced DEBIT/CREDIT entries with `balance_after`, giving a full audit history per account.
- **Validation + RFC 9457** `ProblemDetail` errors; Flyway migrations; Swagger/OpenAPI; Actuator health.

## Run it

```bash
docker compose up --build
# API: http://localhost:8080   Swagger: http://localhost:8080/swagger-ui.html
```

## Try it (curl)

```bash
KEY="X-API-Key: demo-api-key"
# create two accounts
curl -s -H "$KEY" -H 'Content-Type: application/json' -d '{"ownerName":"Alice","email":"alice@example.com","currency":"EUR"}' localhost:8080/api/accounts
curl -s -H "$KEY" -H 'Content-Type: application/json' -d '{"ownerName":"Bob","email":"bob@example.com","currency":"EUR"}' localhost:8080/api/accounts
# deposit 200 into account 1
curl -s -H "$KEY" -H 'Content-Type: application/json' -d '{"amount":200.00}' localhost:8080/api/accounts/1/deposit
# transfer 75.50 (safe to retry with the same Idempotency-Key)
curl -s -H "$KEY" -H 'Idempotency-Key: payment-001' -H 'Content-Type: application/json'   -d '{"sourceAccountId":1,"destinationAccountId":2,"amount":75.50}' localhost:8080/api/transfers
# balances + ledger history
curl -s -H "$KEY" localhost:8080/api/accounts/1
curl -s -H "$KEY" localhost:8080/api/accounts/1/transactions
```

## API

| Method | Path | Notes |
|---|---|---|
| POST | `/api/accounts` | Create account (currency defaults EUR) |
| GET | `/api/accounts/{id}` / `/api/accounts` | Read / list (paginated) |
| POST | `/api/accounts/{id}/deposit` | Credit account |
| POST | `/api/accounts/{id}/withdraw` | Debit; `422` if insufficient |
| POST | `/api/transfers` | Requires `Idempotency-Key` |
| GET | `/api/accounts/{id}/transactions` | Ledger history (paginated) |
| GET | `/api/transactions/{id}` | Single transaction |

## Tests

```bash
mvn verify
```

MockMvc + H2 integration tests cover account creation/deposit, insufficient-funds rollback, balanced ledger entries, idempotent replay (no double charge), idempotency-key conflict `409`, same-account/currency-mismatch/missing-key rejection, validation and API-key enforcement.

## Interview talking points

- Why transfers must be a single ACID transaction, and what breaks if debit and credit are separate calls.
- Idempotency keys: at-least-once clients, safe retries, unique constraint as the last line of defence.
- Optimistic vs pessimistic locking for hot accounts; when I would switch to `SELECT ... FOR UPDATE` (loaded in id order to avoid deadlocks).
- Double-entry bookkeeping: debits always equal credits; deriving balances from the ledger vs storing them.
- `BigDecimal` for money and explicit scale/rounding.

## Limitations & roadmap

- Demo API key; production needs OAuth2/JWT, per-customer ownership checks, audit logging, rate limiting.
- No FX conversion, fees, limits, scheduled/recurring payments, or external rails (SEPA Instant).
- Roadmap: transactional outbox + Kafka `payment.completed` events, account statements (PDF/CSV), Testcontainers PostgreSQL tests, JWT security.
