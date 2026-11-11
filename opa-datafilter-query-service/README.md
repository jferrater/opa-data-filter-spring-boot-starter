# opa-datafilter-query-service

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](../LICENSE)
[![Java](https://img.shields.io/badge/Java-25%20%7C%2021%20LTS-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Container-blue.svg)](Dockerfile)

A standalone Spring Boot REST microservice that allows developers, security architects, and CI pipelines to test, preview, and verify the translation of Open Policy Agent (OPA) [Partial Evaluation Requests](https://www.openpolicyagent.org/docs/latest/rest-api/#compile-api) into SQL or MongoDB queries without needing a running database.

---

## Prerequisites

* Open Policy Agent Server **v1.22.3** (or >= v0.20.0) running with policies loaded.
* Java 21 LTS or Java 25 (if running from source).
* Docker (optional, for containerized deployment).

---

## Quickstart

### 1. Configure OPA Endpoint (`src/main/resources/application.yml`)

```yaml
server:
  port: 8727
  servlet:
    context-path: /opa-query-service/v1

opa:
  authorization:
    url: http://localhost:8181/v1/compile
```

### 2. Run the Service

```bash
# Run locally with Gradle
./gradlew bootRun

# Or build and run with Docker
docker build -t opa-query-service .
docker run -p 8727:8727 -e OPA_AUTHORIZATION_URL=http://host.docker.internal:8181/v1/compile opa-query-service
```

* **Base URL**: `http://localhost:8727/opa-query-service/v1`
* **Swagger UI API Documentation**: `http://localhost:8727/opa-query-service/v1/swagger-ui.html`

---

## API Reference

### `POST /opa-query-service/v1/query`

Translates a partial evaluation request payload into a target database query dialect.

#### Query Parameters

| Parameter | Type | Required | Values | Description |
|---|---|---|---|---|
| `type` | String | **Yes** | `sql`, `mongodb` (case-insensitive) | The target database query dialect to translate into. |

#### Request Body (`application/json`)

```json
{
  "query": "data.petclinic.authz.allow = true",
  "input": {
    "method": "GET",
    "path": ["pets", "fluffy"],
    "subject": {
      "user": "alice",
      "location": "SOMA"
    }
  },
  "unknowns": ["data.pets"]
}
```

---

### Example: Translating to SQL (`?type=sql`)

#### Request
```bash
curl -X POST "http://localhost:8727/opa-query-service/v1/query?type=sql" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "data.petclinic.authz.allow = true",
    "input": {
      "method": "GET",
      "path": ["pets", "fluffy"],
      "subject": {
        "user": "alice",
        "location": "SOMA"
      }
    },
    "unknowns": ["data.pets"]
  }'
```

#### Response (`200 OK`)
```json
{
  "result": "SELECT * FROM pets WHERE (pets.owner = 'alice' AND pets.name = 'fluffy') OR (pets.veterinarian = 'alice' AND pets.clinic = 'SOMA' AND pets.name = 'fluffy');"
}
```

---

### Example: Translating to MongoDB (`?type=mongodb`)

#### Request
```bash
curl -X POST "http://localhost:8727/opa-query-service/v1/query?type=mongodb" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "data.petclinic.authz.allow = true",
    "input": {
      "method": "GET",
      "path": ["pets", "fluffy"],
      "subject": {
        "user": "alice",
        "location": "SOMA"
      }
    },
    "unknowns": ["data.pets"]
  }'
```

#### Response (`200 OK`)
```json
{
  "result": "{\"$or\": [{\"owner\": \"alice\", \"name\": \"fluffy\"}, {\"veterinarian\": \"alice\", \"clinic\": \"SOMA\", \"name\": \"fluffy\"}]}"
}
```

---

### Error Handling

The service provides consistent, structured error envelopes:

```json
{
  "errors": [
    {
      "errorCode": 400,
      "message": "Unsupported query type 'dynamodb'. Supported types are: 'sql', 'mongodb'"
    }
  ]
}
```

---

## Testing

```bash
# Run unit tests (14 tests)
./gradlew test
```
