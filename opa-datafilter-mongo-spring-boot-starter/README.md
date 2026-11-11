# opa-datafilter-mongo-spring-boot-starter

[![Maven Central](https://img.shields.io/maven-central/v/com.github.jferrater/opa-datafilter-mongo-spring-boot-starter?label=opa-datafilter-mongo-spring-boot-starter)](https://search.maven.org/artifact/com.github.jferrater/opa-datafilter-mongo-spring-boot-starter)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](../LICENSE)
[![Java](https://img.shields.io/badge/Java-25%20%7C%2021%20LTS-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen.svg)](https://spring.io/projects/spring-boot)

A Spring Boot starter that integrates Open Policy Agent (OPA) Partial Evaluation with **Spring Data MongoDB**, dynamically translating OPA compiler AST responses into MongoDB `Query` and `Criteria` objects.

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
    implementation 'org.springframework.boot:spring-boot-starter-data-mongodb'
    implementation 'com.github.jferrater:opa-datafilter-mongo-spring-boot-starter:1.0.0-SNAPSHOT'
}
```

### Maven
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
<dependency>
    <groupId>com.github.jferrater</groupId>
    <artifactId>opa-datafilter-mongo-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

---

## Features

* **Dynamic MongoDB Criteria (`AstToMongoDBQuery`)**: Converts DNF policy rules into MongoDB `$or`, `$and`, and comparison criteria objects.
* **Overridden Repository Methods**: Automatically enforces authorization on:
  * `findAll()`
  * `findAll(Sort sort)`
  * `findAll(Pageable pageable)`
* **Nested Document Dot-Notation**: Automatically resolves nested document paths (e.g. `data.pets[i].address.city` ➔ `{"address.city": "value"}`).
* **Operator Parity**: Full support for `=`, `<>` / `!=` (`$ne`), `<`, `<=`, `>`, `>=`, and unconditional permits/denials.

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
  data:
    mongodb:
      uri: "mongodb://admin:KaonNa2@localhost:27017/petprofiles?authSource=admin"
```

### 2. Define the Document

```java
package com.example.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pets")
public class PetDocument {

    @Id
    private String id;
    @Indexed
    private String name;
    @Indexed
    private String owner;
    @Indexed
    private String veterinarian;
    private String clinic;

    // Standard getters, setters, and constructors
}
```

### 3. Create the Repository

Extend `OpaDataFilterMongoRepository<T, ID>`:

```java
package com.example.repository;

import com.example.model.PetDocument;
import com.github.jferrater.opadatafiltermongospringbootstarter.repository.OpaDataFilterMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PetRepository extends OpaDataFilterMongoRepository<PetDocument, String> {
}
```

### 4. Enable MongoDB Repositories

Configure `@EnableMongoRepositories` with `repositoryFactoryBeanClass = OpaMongoRepositoryFactoryBean.class`:

```java
package com.example.config;

import com.github.jferrater.opadatafiltermongospringbootstarter.repository.OpaMongoRepositoryFactoryBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(
        basePackages = "com.example.repository",
        repositoryFactoryBeanClass = OpaMongoRepositoryFactoryBean.class
)
public class MongoConfig {
}
```

---

## Testing

```bash
# Run unit tests (21 tests)
./gradlew test

# Run integration tests against live MongoDB container (Docker required)
./gradlew integrationTest
```

## Example Application
* [opa-data-filter-mongo-demo](https://github.com/jferrater/opa-data-filter-mongo-demo)
