# opa-datafilter-core

[![Maven Central](https://img.shields.io/maven-central/v/com.github.jferrater/opa-datafilter-core?label=opa-datafilter-core)](https://search.maven.org/artifact/com.github.jferrater/opa-datafilter-core)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](../LICENSE)
[![Java](https://img.shields.io/badge/Java-25%20%7C%2021%20LTS-orange.svg)](https://openjdk.org/)
[![OPA](https://img.shields.io/badge/OPA-v1.22.3-purple.svg)](https://www.openpolicyagent.org/)

The foundational core library providing Open Policy Agent (OPA) Compile API integration, Abstract Syntax Tree (AST) deserialization, and dynamic query translation. It serves as the query-translation engine for both the JPA and MongoDB Spring Boot starters.

---

## Core Capabilities

* **OPA Compile Client (`OpaClientService`)**: Sends partial evaluation requests (`POST /v1/compile`) to the OPA daemon and receives simplified policy AST responses.
* **Automatic Request Context (`DefaultPartialRequest`)**: Inspects Spring `HttpServletRequest` to extract HTTP methods, URL path segments, subject credentials (Basic Auth username or Bearer JWT token), and mapped custom HTTP header attributes.
* **AST Deserialization (`PredicateDeserializer`)**: Robust Jackson deserializer supporting OPA v0.20 through v1.22.x AST responses, including single-term expressions, boolean negation (`"negated": true`), floating-point numbers, and null nodes.
* **Predicate Translation (`PredicateConverter`)**: Transforms OPA AST predicates into unified `SqlPredicate` models. Intelligently detects and inverts comparison operators when operands are reversed (e.g. `10 < pet.age` ➔ `pets.age > 10`), resolves multi-level nested reference paths (`data.pets[i].address.city`), and handles negation.
* **SQL Query Generation (`AstToSql`)**: Generates standards-compliant SQL `WHERE` clauses from DNF AST query branches with strong typing (unquoted numbers/booleans, `IS NULL` / `IS NOT NULL`, escaped string literals).
* **Unconditional Evaluation**: Gracefully handles unconditional permits (`[[]]`) by generating queries without WHERE clauses, and unconditional denials (`[]`) by throwing `PartialEvaluationException`.

---

## Installation

> For local development, publish the snapshot locally using `./gradlew publishToMavenLocal` and ensure `mavenLocal()` is included in your project's `repositories`.

### Gradle
```groovy
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation 'com.github.jferrater:opa-datafilter-core:1.0.0-SNAPSHOT'
}
```

### Maven
```xml
<dependency>
    <groupId>com.github.jferrater</groupId>
    <artifactId>opa-datafilter-core</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

---

## Programmatic Usage

### 1. Translating OPA Responses to SQL

```java
// 1. Create a partial request
PartialRequest request = PartialRequest.builder()
        .query("data.petclinic.authz.allow = true")
        .unknown("data.pets")
        .httpMethod("GET")
        .httpPath(List.of("pets", "fluffy"))
        .input("subject", Map.of("user", "alice", "location", "SOMA"))
        .build();

// 2. Fetch compile response and generate SQL
OpaConfig config = new OpaConfig();
config.setUrl("http://localhost:8181/v1/compile");
OpaClientService opaClient = new OpaClientService(config);

String sql = opaClient.getExecutableSqlStatements(request);
// Output:
// SELECT * FROM pets WHERE (pets.owner = 'alice' AND pets.name = 'fluffy') OR (pets.veterinarian = 'alice' AND pets.clinic = 'SOMA' AND pets.name = 'fluffy');
```

---

## Supported Operators

| OPA AST Operator | SQL Representation | Description |
|---|---|---|
| `eq`, `equal`, `==`, `=` | `=` | Equality |
| `neq`, `!=`, `<>` | `<>` | Non-equality |
| `gt`, `>` | `>` | Greater than |
| `gte`, `>=` | `>=` | Greater than or equal to |
| `lt`, `<` | `<` | Less than |
| `lte`, `<=` | `<=` | Less than or equal to |
| `= null` | `IS NULL` | Null check |
| `!= null` | `IS NOT NULL` | Not-null check |

---

## Development & Testing

```bash
# Build and run unit tests (35 tests)
./gradlew test

# Run integration tests against live OPA v1.22.3, Postgres, and MariaDB containers (Docker required)
./gradlew integrationTest
```
