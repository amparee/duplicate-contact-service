# Duplicate Contact Service

Simple Spring Boot take-home exercise.

Given a list of contacts, the app finds possible duplicate pairs in memory and returns:
- the two contact ids
- a score
- an accuracy level: `HIGH`, `MEDIUM`, or `LOW`

## Rules

The matching is intentionally simple:
- exact email = 50
- exact first name = 15
- same first 3 letters of first name = 5
- exact last name = 20
- exact zip code = 10
- same address after normalization, or one contains the other = 15

Accuracy:
- `HIGH` = 70+
- `MEDIUM` = 40+
- `LOW` = 25+
- below 25 = ignored

## Run

```bash
mvn spring-boot:run
```

## Test

```bash
mvn test
```

## Endpoint

`POST /api/contacts/matches`

Request body: JSON array of contacts.

Example:

```json
[
  {
    "id": "A",
    "firstName": "Alice",
    "lastName": "Smith",
    "email": "alice@example.com",
    "zipCode": "10001",
    "address": "12 Main St"
  },
  {
    "id": "B",
    "firstName": "Alice",
    "lastName": "Smith",
    "email": "alice@example.com",
    "zipCode": "10001",
    "address": "12 Main Street"
  }
]
```
