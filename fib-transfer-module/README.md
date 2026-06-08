# Inter-Account Transfer & Standing Order Module

Spring Boot 4 / Java 25 implementation of an internal bank transfer module supporting one-time transfers, recurring standing orders, double-entry bookkeeping, idempotency, FX conversion, audit history, Liquibase schema versioning, H2 database, Docker deployment and Postman assets.

## Run

```bash
docker compose up --build
```

Application URL:

```text
http://localhost:8080
```

Default API key for local Docker profile:

```text
X-FIB-AUTH: change-me-dev-key
```

The API key is loaded from environment variable:

```text
FIB_API_KEY
```

and is not hardcoded in Java source code.

FX rate is loaded from:

```text
FX_RATE_USD_TO_EUR
```

Default value:

```text
0.86
```

## Build and Test Locally

Requirements:

* Java 25
* Maven 3.9+

Run tests:

```bash
mvn clean test
```

Run locally:

```bash
mvn spring-boot:run
```

Build artifact:

```bash
mvn clean package
```

## Architecture Decisions

* Account balance updates and ledger creation execute within a single transactional boundary.
* Source and destination accounts are loaded using pessimistic locking (`PESSIMISTIC_WRITE`) to prevent concurrent lost updates.
* Every successful transfer generates exactly two ledger entries:

  * DEBIT on the source account
  * CREDIT on the destination account
* Ledger entries are append-only. The application exposes no update or delete operations for ledger records.
* Idempotency is implemented through `idempotency_records`. Duplicate requests return the original stored response without re-executing the transfer.
* Idempotency keys expire after 24 hours.
* Standing orders are persisted and soft-deleted using `active=false`.
* Scheduled execution is protected with ShedLock to guarantee single execution across multiple application instances.
* Log4j2 asynchronous logging is enabled using LMAX Disruptor.
* Global exception handling is implemented through `@RestControllerAdvice`.

## Audit Trail

The application maintains a full audit trail of transfer execution attempts.

Each transfer attempt records:

* Source account
* Destination account
* Amount
* Status (SUCCESS / FAILED)
* Failure reason
* Correlation ID
* Timestamp

Both successful and failed transfers are persisted.

Audit history can be queried through:

```text
GET /api/v1/transfer-attempts
```

Supported filters:

* sourceIban
* destinationIban
* status
* correlationId
* dateFrom
* dateTo

Results are paginated using:

```text
page
size
```

## Database Versioning

Liquibase is used for schema versioning.

Changesets:

```text
001-schema.yaml
```

Creates database schema.

```text
002-seed-data.yaml
```

Seeds initial accounts.

```text
003-transfer-attempts.yaml
```

Creates audit trail tables.

## API Endpoints

### Transfers

* `POST /api/v1/transfers`
* `GET /api/v1/transfers/{id}`

### Ledger

* `GET /api/v1/ledger`

### Accounts

* `GET /api/v1/accounts`
* `GET /api/v1/accounts/{iban}`

### Standing Orders

* `POST /api/v1/standing-orders`
* `GET /api/v1/standing-orders`
* `GET /api/v1/standing-orders/{id}`
* `DELETE /api/v1/standing-orders/{id}`

### Audit

* `GET /api/v1/transfer-attempts`

## Example Transfer

```bash
curl -X POST http://localhost:8080/api/v1/transfers \
  -H "Content-Type: application/json" \
  -H "X-FIB-AUTH: change-me-dev-key" \
  -H "X-Idempotency-Key: $(uuidgen)" \
  -d '{
        "sourceIban":"BG01FINV001",
        "destinationIban":"BG01FINV002",
        "amount":100
      }'
```

## Seeded Accounts

| IBAN        | Owner          | Currency |  Balance |
| ----------- | -------------- | -------- | -------: |
| BG01FINV001 | Ivan Petrov    | USD      | 10000.00 |
| BG01FINV002 | Maria Koleva   | EUR      |  5000.00 |
| BG01FINV003 | Georgi Ivanov  | USD      |  2500.00 |
| BG01FINV004 | Elena Todorova | EUR      |  8000.00 |

## Postman

The repository contains:

```text
postman/FIB-Transfer-3.postman_collection (1).json
postman/FIB-Transfer-3.postman_environment (1).json
```

The collection covers:

* Accounts
* One-time transfers
* Idempotency
* Ledger queries and filters
* Standing orders
* Audit history

## Verification

After cloning the repository and running:

```bash
docker compose up --build
```

the following scenarios can be verified through the provided Postman collection:

1. Seeded accounts return expected balances.
2. Same-currency transfers update balances correctly.
3. Cross-currency transfers apply the configured FX rate.
4. Duplicate idempotency keys return the original response.
5. Daily transfer limit violations return HTTP 422.
6. Ledger queries support filtering and pagination.
7. Standing orders execute automatically according to their configured cron schedule.
