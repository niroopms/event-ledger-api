# Event Ledger API

A Spring Boot REST API for processing financial transaction events with support for:

- Idempotent event processing
- Out-of-order event handling
- Balance computation
- OpenAPI/Swagger documentation
- H2 in-memory database
- Integration tests

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Data JPA
- H2 Database
- Maven
- Swagger/OpenAPI


## APIs

| Method | Endpoint |
|---|---|
| POST | /events |
| GET | /events/{id} |
| GET | /events?account={accountId} |
| GET | /accounts/{accountId}/balance |

## Features

### Idempotency
Duplicate events are ignored using eventId uniqueness checks.

### Out-of-Order Events
Events are stored and processed independent of arrival order.

### Validation
Input validation using Bean Validation.

## Example Event

```json
{
  "eventId": "evt-001",
  "accountId": "acct-123",
  "type": "CREDIT",
  "amount": 150.00,
  "currency": "USD",
  "eventTimestamp": "2026-05-15T14:02:11Z"
}
```



## Run Application

```bash
mvn spring-boot:run

also Use Docker to Run, check below for the steps. 
```

## Run Tests

```bash
mvn test
```

## Swagger UI

http://localhost:8080/swagger-ui/index.html

## H2 Console

http://localhost:8080/h2-console


## Run Using Docker File.


Git Bash
 
```bash
git clone <repo-url>
```

Then Build Maven:

```bash
mvn clean package or mvn clean install
```

Docker Build:

```bash
docker build -t event-ledger-api .
```

Run Docker:

```bash
docker run -p 8080:8080 event-ledger-api
```



