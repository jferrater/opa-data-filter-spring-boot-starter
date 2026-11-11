# opa-datafilter-jpa-spring-boot-starter

[![Maven Central](https://img.shields.io/maven-central/v/com.github.jferrater/opa-datafilter-jpa-spring-boot-starter?label=opa-datafilter-jpa-spring-boot-starter)](https://search.maven.org/artifact/com.github.jferrater/opa-datafilter-jpa-spring-boot-starter)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](../LICENSE)
[![Java](https://img.shields.io/badge/Java-25%20%7C%2021%20LTS-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen.svg)](https://spring.io/projects/spring-boot)

A Spring Boot starter that integrates Open Policy Agent (OPA) Partial Evaluation directly with **Spring Data JPA**, translating policy constraints into native database criteria via JPA Criteria API.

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
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'com.github.jferrater:opa-datafilter-jpa-spring-boot-starter:1.0.0-SNAPSHOT'
}
```

### Maven
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>com.github.jferrater</groupId>
    <artifactId>opa-datafilter-jpa-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

---

## Features

* **Dynamic Criteria API Querying (`TypedQueryBuilder`)**: Compiles OPA partial evaluation results into type-safe JPA `CriteriaQuery` predicates across all standard relational databases.
* **Overridden Repository Methods**: Automatically enforces authorization on:
  * `findAll()`
  * `findAll(Sort sort)`
  * `findAll(Pageable pageable)` (with `Specification.unrestricted()` count query integration)
* **Nested Path Navigation**: Navigates multi-level entity paths and embedded attributes (e.g. `pets.address.city`).
* **Operator Parity**: Supports `=`, `<>`, `<`, `<=`, `>`, `>=`, `IS NULL`, and `IS NOT NULL` across any Java `Comparable` entity fields (`Double`, `Long`, `Integer`, `String`, etc.).
* **Native Query Support (`AbstractOpaJpaDao`)**: Provides an abstract base class for executing raw SQL queries filtered by OPA.

---

## Usage

### 1. Configuration (`application.yml`)

```yaml
opa:
  authorization:
    url: "http://localhost:8181/v1/compile"
    data-filter-enabled: true
  partial-request:
    query: "data.petclinic.authz.allow = true"
    unknowns:
      - "data.pets"
    user-attribute-to-http-header-map:
      location: "X-User-Location"

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/petclinic
    username: postgres
    password: password
```

### 2. Define the Entity (Jakarta Persistence)

```java
package com.example.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pets")
public class PetEntity {

    @Id
    private Long id;
    private String name;
    private String owner;
    private String veterinarian;
    private String clinic;

    // Standard getters, setters, and constructors
}
```

### 3. Create the Repository

Extend `OpaDataFilterRepository<T, ID>`:

```java
package com.example.repository;

import com.example.model.PetEntity;
import com.github.jferrater.opadatafilterjpaspringbootstarter.repository.OpaDataFilterRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PetRepository extends OpaDataFilterRepository<PetEntity, Long> {
}
```

### 4. Enable JPA Repositories

Configure `@EnableJpaRepositories` with `repositoryFactoryBeanClass = OpaRepositoryFactoryBean.class`:

```java
package com.example.config;

import com.github.jferrater.opadatafilterjpaspringbootstarter.repository.OpaRepositoryFactoryBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.example.repository",
        repositoryFactoryBeanClass = OpaRepositoryFactoryBean.class
)
public class JpaConfig {
}
```

---

## Native Query DAO Alternative (`AbstractOpaJpaDao`)

For applications that need direct native SQL queries:

```java
@Repository
public class PetDao extends AbstractOpaJpaDao<PetEntity> {

    @PostConstruct
    public void init() {
        setClazz(PetEntity.class);
    }
}
```

Call `petDao.filterData()` to execute the query against the database.

---

## Testing

```bash
# Run unit tests (31 tests)
./gradlew test
```

## Example Application
* [opa-data-filter-jpa-demo](https://github.com/jferrater/opa-data-filter-jpa-demo)
