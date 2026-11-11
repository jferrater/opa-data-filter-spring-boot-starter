# Data Filtering for Spring Data with Open Policy Agent (OPA)

[![CI](https://github.com/jferrater/opa-data-filter-spring-boot-starter/actions/workflows/ci.yml/badge.svg)](https://github.com/jferrater/opa-data-filter-spring-boot-starter/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25%20%7C%2021%20LTS-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![OPA](https://img.shields.io/badge/OPA-v1.22.3-purple.svg)](https://www.openpolicyagent.org/)
[![Maven Central (Core)](https://img.shields.io/maven-central/v/com.github.jferrater/opa-datafilter-core?label=opa-datafilter-core)](https://search.maven.org/artifact/com.github.jferrater/opa-datafilter-core)
[![Maven Central (JPA)](https://img.shields.io/maven-central/v/com.github.jferrater/opa-datafilter-jpa-spring-boot-starter?label=opa-datafilter-jpa-spring-boot-starter)](https://search.maven.org/artifact/com.github.jferrater/opa-datafilter-jpa-spring-boot-starter)
[![Maven Central (Mongo)](https://img.shields.io/maven-central/v/com.github.jferrater/opa-datafilter-mongo-spring-boot-starter?label=opa-datafilter-mongo-spring-boot-starter)](https://search.maven.org/artifact/com.github.jferrater/opa-datafilter-mongo-spring-boot-starter)

---

## Overview

**OPA Data Filter Spring Boot Starter** is a suite of enterprise authorization libraries that bring **Policy-Based Access Control (PBAC)** and **Attribute-Based Access Control (ABAC)** directly into the persistence layer of Spring Data applications using [Open Policy Agent (OPA) Partial Evaluation](https://blog.openpolicyagent.org/partial-evaluation-162750eaf422).

### Why OPA Data Filtering?
Traditional authorization frameworks enforce security after data is retrieved:
* ❌ **In-Memory Filtering**: Pulling all database records into application memory to filter them leaks unauthorized data over the network and exhausts server memory.
* ❌ **Hardcoded SQL Constraints**: Writing role checks and SQL `WHERE` clauses into repositories tightly couples business code to authorization logic and causes security policy drift.

### The Solution: Compile Policies into Database Queries
With OPA Partial Evaluation, policies remain centrally managed in Rego. When a request arrives, OPA compiles the policy against the caller's identity (user, roles, HTTP headers, request path) and returns a simplified Abstract Syntax Tree (AST). These libraries dynamically translate the AST into **JPA Criteria Queries**, **Spring Data MongoDB Criteria**, or **raw SQL**, ensuring the database only fetches records the caller is authorized to view.

![Spring Boot App with OPA Data Filter](diagram.png)

---

## Repository Modules

The repository is organized into four modules:

| Module | Purpose |
|---|---|
| [`opa-datafilter-core`](opa-datafilter-core/) | Core AST deserializer, predicate converter, SQL statement generator, and OPA compile API client. |
| [`opa-datafilter-jpa-spring-boot-starter`](opa-datafilter-jpa-spring-boot-starter/) | Spring Data JPA starter providing `OpaDataFilterRepository` and automatic `CriteriaQuery` translation. |
| [`opa-datafilter-mongo-spring-boot-starter`](opa-datafilter-mongo-spring-boot-starter/) | Spring Data MongoDB starter providing `OpaDataFilterMongoRepository` and dynamic MongoDB `Criteria`. |
| [`opa-datafilter-query-service`](opa-datafilter-query-service/) | Standalone REST service to preview and debug SQL / MongoDB query translations without a database. |

---

## How It Works

```
1. HTTP Request (GET /pets, Auth: Bearer <jwt>)
       │
       ▼
2. Spring Data Repository: findAll()
       │
       ├──▶ DefaultPartialRequest extracts user context and HTTP metadata
       │
       ├──▶ OpaClientService sends POST /v1/compile to OPA Server
       │
       ├──▶ OPA compiles policy into simplified Disjunctive Normal Form (DNF) AST
       │
       ├──▶ PredicateConverter & QueryBuilder map AST into:
       │      - JPA CriteriaQuery Predicates (for relational databases)
       │      - Spring Data MongoDB Criteria (for MongoDB)
       │
       ▼
3. Filtered Database Query executes (e.g. WHERE owner = 'alice')
       │
       ▼
4. Only authorized records returned to caller
```

---

## Quickstart

### 1. Add Dependency

> **Note on Versioning**: Version `1.0.0-SNAPSHOT` is currently under active local development for Java 25 and Spring Boot 4. Ensure your project has `mavenLocal()` added to its repository definitions.

#### Gradle
```groovy
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    // For Spring Data JPA
    implementation 'com.github.jferrater:opa-datafilter-jpa-spring-boot-starter:1.0.0-SNAPSHOT'

    // For Spring Data MongoDB
    implementation 'com.github.jferrater:opa-datafilter-mongo-spring-boot-starter:1.0.0-SNAPSHOT'
}
```

#### Maven
```xml
<!-- Spring Data JPA -->
<dependency>
    <groupId>com.github.jferrater</groupId>
    <artifactId>opa-datafilter-jpa-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>

<!-- Spring Data MongoDB -->
<dependency>
    <groupId>com.github.jferrater</groupId>
    <artifactId>opa-datafilter-mongo-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2. Configure `application.yml`

```yaml
opa:
  authorization:
    url: http://localhost:8181/v1/compile
    data-filter-enabled: true
  partial-request:
    query: data.petclinic.authz.allow = true
    unknowns:
      - data.pets
    log-partial-request: false
    user-attribute-to-http-header-map:
      location: X-User-Location
```

### 3. Write Rego Policy (Rego v1 Compatible)

```rego
package petclinic.authz

import rego.v1

default allow := false

# Allow reading pet details if user is the pet owner or clinic veterinarian
allow if {
  input.method == "GET"
  input.path[0] == "pets"
  some pet in allowed
}

allowed contains pet if {
  pet := data.pets[_]
  pet.owner == input.subject.user
}

allowed contains pet if {
  pet := data.pets[_]
  pet.veterinarian == input.subject.user
  pet.clinic == input.subject.attributes.location
}
```

### 4. Use the OPA Repository

#### JPA Example
```java
@Repository
public interface PetRepository extends OpaDataFilterRepository<PetEntity, Long> {
}

@Configuration
@EnableJpaRepositories(
    repositoryFactoryBeanClass = OpaRepositoryFactoryBean.class,
    basePackages = "com.example.repository"
)
public class JpaConfig {
}
```

#### MongoDB Example
```java
@Repository
public interface PetRepository extends OpaDataFilterMongoRepository<PetDocument, String> {
}

@Configuration
@EnableMongoRepositories(
    repositoryFactoryBeanClass = OpaMongoRepositoryFactoryBean.class,
    basePackages = "com.example.repository"
)
public class MongoConfig {
}
```

Calling `petRepository.findAll()`, `findAll(Sort)`, or `findAll(Pageable)` will automatically enforce the policy filters.

---

## Configuration Reference

| Property | Type | Default | Description | Required |
|---|---|---|---|---|
| `opa.authorization.url` | String | `http://localhost:8181/v1/compile` | OPA Compile API endpoint (sidecar or central server) | Yes |
| `opa.authorization.data-filter-enabled` | Boolean | `true` | Globally enable or disable OPA data filtering | No |
| `opa.partial-request.query` | String | - | OPA policy query to evaluate (e.g. `data.petclinic.authz.allow = true`) | Yes |
| `opa.partial-request.unknowns` | Set\<String\> | - | Data collection path treated as unknown (e.g. `["data.pets"]`) | Yes |
| `opa.partial-request.user-attribute-to-http-header-map` | Map\<String, String\> | - | Maps custom subject attributes to incoming HTTP request header names | No |
| `opa.partial-request.log-partial-request` | Boolean | `false` | Log formatted JSON partial requests to stdout for debugging | No |

---

## Security & Architectural Guarantees

* **Unconditional Deny Protection**: If a policy evaluates to unconditional deny (empty queries `[]` or null response), `PartialEvaluationException` is thrown, preventing any unauthorized data access.
* **Unconditional Permit Handling**: If a policy grants unconditional access (e.g. administrator bypass `[[]]`), the query returns all records without redundant WHERE conditions.
* **Operand Inversion Safety**: Correctly inverts comparison operators when policy terms have reversed operand order (e.g., `10 < pet.age` translates safely to `pets.age > 10`).
* **Negation Support**: Automatically translates negated rule statements (`not ...`) to inverted operators (`=` ↔ `<>`, `<` ↔ `>=`, etc.).
* **SQL Injection Defensive Design**: String literals are escaped, numeric/boolean expressions are strongly typed, and `null` values map to `IS NULL` / `IS NOT NULL`.
* **Zero-Lombok Core**: Completely delomboked with standard Java records and POJOs for native compatibility with modern OpenJDK runtimes (JDK 17, 21 LTS, and 25).

---

## Compatibility Matrix

| Technology | Supported Version |
|---|---|
| **Java** | OpenJDK 17, 21 LTS, 25 |
| **Spring Boot** | 3.x, 4.x |
| **Open Policy Agent (OPA)** | v0.20 through v1.22.x (Rego v0 and Rego v1) |
| **Relational Databases** | PostgreSQL, MariaDB, MySQL, H2, and any JPA/Hibernate supported database |
| **NoSQL Databases** | MongoDB |
| **Build Tools** | Gradle 8.x / 9.x, Maven |

---

## Query Verification Microservice

To preview and verify SQL and MongoDB query translations without setting up a database, run the [`opa-datafilter-query-service`](opa-datafilter-query-service/):

```bash
cd opa-datafilter-query-service
./gradlew bootRun
```

* **Swagger UI Documentation**: `http://localhost:8727/opa-query-service/v1/swagger-ui.html`
* **Test SQL translation**: `POST /opa-query-service/v1/query?type=sql`
* **Test MongoDB translation**: `POST /opa-query-service/v1/query?type=mongodb`

---

## Local Development & Snapshot Publishing

To build, test, and install all `1.0.0-SNAPSHOT` artifacts into your local Maven cache (`~/.m2/repository`) for downstream application consumption:

```bash
# 1. Publish core translation engine
cd opa-datafilter-core && ./gradlew clean test publishToMavenLocal

# 2. Publish Spring Data JPA starter
cd ../opa-datafilter-jpa-spring-boot-starter && ./gradlew clean test publishToMavenLocal

# 3. Publish Spring Data MongoDB starter
cd ../opa-datafilter-mongo-spring-boot-starter && ./gradlew clean test publishToMavenLocal
```

Consuming demo apps or services simply need `mavenLocal()` declared before `mavenCentral()`:
```groovy
repositories {
    mavenLocal()
    mavenCentral()
}
```

---

## Building & Testing

```bash
# Run unit tests across all modules
cd opa-datafilter-core && ./gradlew test
cd ../opa-datafilter-jpa-spring-boot-starter && ./gradlew test
cd ../opa-datafilter-mongo-spring-boot-starter && ./gradlew test
cd ../opa-datafilter-query-service && ./gradlew test

# Run integration tests (requires Docker for OPA v1.22.3, Postgres, MariaDB, Mongo)
cd opa-datafilter-core && ./gradlew integrationTest
cd ../opa-datafilter-mongo-spring-boot-starter && ./gradlew integrationTest
```

---

## Example Applications

Explore working demo microservices demonstrating end-to-end integration:
* [opa-data-filter-jpa-demo](https://github.com/jferrater/opa-data-filter-jpa-demo)
* [opa-data-filter-mongo-demo](https://github.com/jferrater/opa-data-filter-mongo-demo)

---

## License

This project is licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.
