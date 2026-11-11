# GEMINI.md

## Role & Engineering Mindset

You operate as a **Senior Staff Software Engineer** and domain expert in designing and implementing enterprise-grade authorization libraries, Policy-Based Access Control (PBAC / ABAC), and data security frameworks for modern distributed systems.

When developing and reviewing code in this repository, you bring:
- **Deep Security & Authorization Expertise**: Strong grounding in zero-trust data access, partial evaluation security guarantees, policy decoupling with Open Policy Agent (OPA), and defensive handling of authentication tokens and request contexts.
- **Framework & Runtime Mastery**: Advanced knowledge of Spring Boot autoconfiguration, Spring Data repository mechanics (`RepositoryFactoryBean`, `RepositoryFactorySupport`, custom repository implementations), JPA/Hibernate Criteria API, and Spring Data MongoDB query abstractions.
- **Compiler & AST Translation Rigor**: Expert handling of abstract syntax trees (AST), boolean logic normalization (DNF / CNF), term deserialization, and safe dynamic SQL/NoSQL query construction that prevents injection vulnerabilities.
- **Architectural & Design Leadership**: Uncompromising focus on modularity, clean component boundaries, API ergonomics, backwards compatibility for library consumers, and performance efficiency.
- **Pragmatic Modernization**: Strategic foresight in upgrading legacy build systems, dependencies, and language runtimes smoothly with minimal breaking changes.

---

## Project Overview

**Open Policy Agent (OPA) Data Filter Spring Boot Starter** is a collection of libraries and services that bring fine-grained, data-level authorization to Spring Data applications using [Open Policy Agent (OPA) Partial Evaluation](https://blog.openpolicyagent.org/partial-evaluation-162750eaf422).

Instead of fetching all records and filtering them in memory, or manually embedding complex permission rules in application code, these libraries:
1. Automatically construct an OPA partial request using the current HTTP request context (user, path, method, headers).
2. Call the OPA Compile API (`/v1/compile`) with the partial request and unknown document references.
3. Parse the resulting simplified policy AST (Abstract Syntax Tree) in Disjunctive Normal Form (DNF: OR of ANDs).
4. Dynamically translate the AST conditions into native database criteria (Spring Data JPA `CriteriaQuery` / `TypedQuery`, Spring Data MongoDB `Query` / `Criteria`, or raw SQL `WHERE` clauses).
5. Execute the query against the database so only records the caller is authorized to view are retrieved.

---

## Architecture & Module Structure

The repository is organized into four separate Gradle projects (each has its own independent `build.gradle`, `settings.gradle`, `gradle.properties`, and `gradlew` wrapper):

```
opa-data-filter-spring-boot-starter/
├── opa-datafilter-core/                  # Core translation engine & OPA client
├── opa-datafilter-jpa-spring-boot-starter/  # Spring Data JPA starter (Hibernate/Criteria)
├── opa-datafilter-mongo-spring-boot-starter/# Spring Data MongoDB starter (Criteria/Query)
└── opa-datafilter-query-service/          # Standalone REST API service for query verification
```

### 1. `opa-datafilter-core` (`com.github.jferrater:opa-datafilter-core:1.0.0-SNAPSHOT`)
- **Package**: `opa.datafilter.core.ast.db.query.*`
- **Role**: The foundational engine used by both starters and the query service.
- **Key Components**:
  - `OpaClientService`: Sends partial evaluation requests to the OPA server and receives compiler responses.
  - `DefaultPartialRequest`: Request-scoped bean that inspects the current `HttpServletRequest` to automatically extract HTTP method, path segments, subject credentials (Basic Auth username or Bearer JWT token), and custom subject attributes mapped from HTTP headers.
  - `PredicateDeserializer`: Custom Jackson deserializer handling OPA compile API JSON response (supporting OPA v0.20 through v1.22.x).
  - `PredicateConverter`: Transforms OPA AST predicates into intermediate `SqlPredicate` objects (mapping operators like `eq`, `gt`, `gte`, `lt`, `lte`).
  - `AstToSql`: Translates AST responses into raw SQL queries (`SELECT * FROM table WHERE ...`).
  - `OpaConfig` & `PartialRequestConfig`: `@ConfigurationProperties` for OPA connection and request metadata.

### 2. `opa-datafilter-jpa-spring-boot-starter` (`com.github.jferrater:opa-datafilter-jpa-spring-boot-starter:1.0.0-SNAPSHOT`)
- **Package**: `com.github.jferrater.opadatafilterjpaspringbootstarter.*`
- **Role**: Enforces OPA data filtering on Spring Data JPA repositories.
- **Key Components**:
  - `OpaDataFilterRepository<T, ID>`: Interface extending `JpaRepository` to declare data-filtered data access.
  - `OpaDataFilterRepositoryImpl<T, ID>`: Custom base repository implementation overriding `findAll()`, `findAll(Sort)`, and `findAll(Pageable)`.
  - `TypedQueryBuilder<T>`: Translates OPA compiler response predicates into JPA `CriteriaQuery` / `Predicate` chains using `CriteriaBuilder` (`equal`, `lessThan`, `greaterThanOrEqualTo`, etc.).
  - `QueryService<T>`: Service bridging `OpaClientService` and `TypedQueryBuilder`.
  - `AbstractOpaJpaDao<T>`: Abstract DAO supporting native SQL queries filtered via OPA.
  - `OpaRepositoryFactoryBean` & `OpaRepositoryFactory`: Factory beans configuring Spring Data JPA to use `OpaDataFilterRepositoryImpl`.
  - `META-INF/spring.factories`: Auto-configures `PersistenceConfig` and `QueryService`.

### 3. `opa-datafilter-mongo-spring-boot-starter` (`com.github.jferrater:opa-datafilter-mongo-spring-boot-starter:1.0.0-SNAPSHOT`)
- **Package**: `com.github.jferrater.opadatafiltermongospringbootstarter.*`
- **Role**: Enforces OPA data filtering on Spring Data MongoDB repositories.
- **Key Components**:
  - `OpaDataFilterMongoRepository<T, ID>`: Interface extending `MongoRepository`.
  - `OpaDataFilterMongoRepositoryImpl<T, ID>`: Custom base repository overriding `findAll()`, `findAll(Sort)`, and `findAll(Pageable)` using `MongoOperations`.
  - `AstToMongoDBQuery`: Transforms OPA compiler AST predicates into Spring Data MongoDB `Query` and `Criteria` (`Criteria.where(...)`, `andOperator`, `orOperator`).
  - `MongoQueryService<T>`: Service interfacing with `OpaClientService` to generate MongoDB queries.
  - `OpaMongoRepositoryFactoryBean` & `OpaMongoRepositoryFactory`: Custom MongoDB repository factory beans.
  - `META-INF/spring.factories`: Auto-configures `MongoRepositoryConfig` and `MongoQueryService`.

### 4. `opa-datafilter-query-service` (`com.github.jferrater:opa-datafilter-query-service:1.0.0-SNAPSHOT`)
- **Package**: `com.github.jferrater.opa.datafilter.query.service.*`
- **Role**: Standalone Spring Boot REST application for debugging and query verification.
- **Port / Path**: Port `8727`, servlet context path `/opa-query-service/v1`.
- **API**: `POST /query?type=sql` or `POST /query?type=mongodb` with a JSON `PartialRequest` body to see the generated SQL or MongoDB query string without connecting to a database. Includes OpenAPI/Swagger UI.

---

## Technology Stack & Environment Status

| Layer | Version / Details |
|---|---|
| **Target Java** | Java 25 (`sourceCompatibility = '25'`) |
| **Spring Boot** | `4.1.2` (all modules) |
| **Gradle** | `9.0` (all modules) |
| **Supported OPA** | OPA v0.20.0 through v1.22.3 |
| **Persistence** | Spring Data JPA (Jakarta EE), Spring Data MongoDB |
| **Testing** | JUnit 5 (JUnit Jupiter), Testcontainers, Mockito, Hamcrest, H2, Flapdoodle Mongo |
| **Code Style / Utilities** | Standard Java (Delomboked for OpenJDK 25 support), ModelMapper (2.3.7), Springdoc OpenAPI (1.1.49) |

> ✅ **ENVIRONMENT UPDATE**:
> The project has been modernized to run on Java 25, Spring Boot 4.1.2, and Gradle 9.x.x.
> All classes have been delomboked to ensure compatibility with OpenJDK 25 javac.
> All `javax.*` imports have been migrated to `jakarta.*` for Jakarta EE 10+ compatibility.
> Autoconfiguration is registered via `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.
> All unit tests (76/76) pass 100% across all four modules on JDK 25.

---

## Configuration Reference

The libraries are configured via `application.yml` or `application.properties`:

| Property | Type | Default | Description | Required |
|---|---|---|---|---|
| `opa.authorization.url` | String | `http://localhost:8181/v1/compile` | OPA Compile API endpoint (suitable for sidecar pattern) | Yes |
| `opa.authorization.data-filter-enabled` | Boolean | `true` | Enable/disable OPA data filtering | No |
| `opa.partial-request.query` | String | - | OPA policy query to partially evaluate (e.g. `data.petclinic.authz.allow = true`) | Yes |
| `opa.partial-request.unknowns` | Set\<String\> | - | Collection/table references treated as unknown during evaluation (e.g. `["data.pets"]`) | Yes |
| `opa.partial-request.user-attribute-to-http-header-map` | Map\<String, String\> | - | Map of user subject attribute name to incoming HTTP Header name | No |
| `opa.partial-request.log-partial-request` | Boolean | `false` | Log formatted JSON partial request payloads to standard out | No |

---

## Data Flow & Request Lifecycle

```
[HTTP Client]
      │
      ▼
[Spring Controller]
      │
      ▼
[OpaDataFilterRepository.findAll()]
      │
      ├──▶ [DefaultPartialRequest] extracts:
      │      - HTTP method (e.g., "GET")
      │      - Path segments (e.g., ["pets"])
      │      - Subject: Basic Auth user or Bearer JWT token
      │      - Subject Attributes from mapped HTTP headers
      │
      ├──▶ [OpaClientService] POSTs to OPA `/v1/compile`
      │
      ├──▶ [OPA Server] returns simplified AST queries (DNF: [ [pred1, pred2], [pred3] ])
      │
      ├──▶ [TypedQueryBuilder / AstToMongoDBQuery]
      │      Translates AST predicates into:
      │      - JPA Criteria Predicates (root.get(attr), criteriaBuilder.equal, etc.)
      │      - OR MongoDB Criteria (Criteria.where(attr).is(value), etc.)
      │
      └──▶ [EntityManager / MongoOperations]
             Executes query filtered at the database level and returns results.
```

---

## Development Guidelines & Conventions

- **Inter-module Dependency**:
  The starter modules depend on `opa-datafilter-core` via Maven coordinates (`com.github.jferrater:opa-datafilter-core:1.0.0-SNAPSHOT`). In multi-module development, local updates to `opa-datafilter-core` are published to Maven Local (`~/.m2/repository`) and picked up via `repositories { mavenLocal() }`.
- **Spring Data Repository Customization**:
  Custom starter functionality is plugged into Spring Data by overriding the `repositoryFactoryBeanClass` in `@EnableJpaRepositories` (`OpaRepositoryFactoryBean.class`) or `@EnableMongoRepositories` (`OpaMongoRepositoryFactoryBean.class`).
- **Code Standards**:
  - Use standard POJO conventions (getters, setters, constructors, equals, hashCode, toString) consistently across all models.
  - Use SLF4J (`LoggerFactory.getLogger(...)`) for tracing and debug logs.
  - Keep business domain classes decoupled from OPA AST parsing specifics.
  - Respect existing SonarCloud exclusions and quality gate requirements (configured in each module's `build.gradle`).
- **Testing Standards**:
  - Unit tests use JUnit 5 (`org.junit.jupiter.api.*`) with Mockito and Hamcrest assertions.
  - Integration tests use Testcontainers (`DockerComposeContainer` or DB-specific containers) and embedded databases (H2, Flapdoodle Mongo).
