# Fruit API H2

REST API for managing fruit stock, built with Spring Boot and H2 in-memory database persistence.

## Table of Contents

- [Description](#description)
- [Features](#features)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [API Endpoints](#api-endpoints)
- [Data Model](#data-model)
- [Validation](#validation)
- [Error Handling](#error-handling)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Docker](#docker)
- [License](#license)

---

## Description

This API manages fruit stock entries, recording the product name and its weight in kilograms for each entry.

It is designed as a backend application following the **MVC (Model-View-Controller)** pattern and Spring Boot best practices.

---

## Features

- Full CRUD operations for fruits
- JPA persistence with H2 in-memory database
- Input data validation with Bean Validation
- Centralized exception handling with GlobalExceptionHandler
- Separation between JPA entities and DTOs
- Automated tests (MockMvc + Mockito)
- Multi-stage build Dockerfile for production
- H2 console for development

---

## Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 LTS | Programming language |
| Spring Boot | 3.5.x | Main framework |
| Spring Data JPA | - | Data persistence |
| H2 Database | - | In-memory database |
| Lombok | - | Boilerplate reduction |
| Maven | - | Dependency management |
| JUnit 5 + Mockito | - | Automated testing |

---

## Project Structure

```
fruit-api-h2/
├── src/main/java/cat/itacademy/s04/t02/n01/fruit_api_h2/
│   ├── FruitApiH2Application.java      # Application entry point
│   ├── controller/
│   │   └── FruitController.java       # REST endpoints
│   ├── model/
│   │   ├── Fruit.java                  # JPA Entity
│   │   └── FruitDto.java               # Data Transfer Object
│   ├── service/
│   │   └── FruitService.java           # Business logic
│   ├── repository/
│   │   └── FruitRepository.java        # Data access
│   ├── mapper/
│   │   └── FruitMapper.java            # Entity <-> DTO conversion
│   └── exception/
│       ├── FruitNotFoundException.java
│       ├── FruitAlreadyExistsException.java
│       └── GlobalExceptionHandler.java  # Centralized error handling
├── src/main/resources/
│   └── application.properties          # Configuration
├── src/test/
│   ├── java/.../
│   │   ├── controller/
│   │   │   └── FruitControllerTest.java
│   │   ├── service/
│   │   │   └── FruitServiceTest.java
│   │   └── FruitApiH2ApplicationTests.java
│   └── resources/
│       └── application.properties      # Test configuration
├── Dockerfile                           # Docker image
└── pom.xml                              # Maven dependencies
```

---

## API Endpoints

| Method | Endpoint | Description | Response Status |
|--------|----------|-------------|-----------------|
| POST | `/fruits` | Create a new fruit | 201 Created |
| GET | `/fruits/getAll` | Get all fruits | 200 OK |
| GET | `/fruits/getOne/{id}` | Get a fruit by ID | 200 OK / 404 Not Found |
| PUT | `/fruits/{id}` | Update an existing fruit | 200 OK / 404 Not Found / 400 Bad Request |
| DELETE | `/fruits/{id}` | Delete a fruit by ID | 204 No Content / 404 Not Found |

### Usage Examples

#### Create a fruit
```bash
curl -X POST http://localhost:8080/fruits \
  -H "Content-Type: application/json" \
  -d '{"name": "Apple", "weightKg": 1.5}'
```

Response (201 Created):
```json
{
  "id": 1,
  "name": "Apple",
  "weightKg": 1.5
}
```

#### Get all fruits
```bash
curl http://localhost:8080/fruits/getAll
```

Response (200 OK):
```json
[
  {"id": 1, "name": "Apple", "weightKg": 1.5},
  {"id": 2, "name": "Banana", "weightKg": 2.0}
]
```

#### Get a fruit by ID
```bash
curl http://localhost:8080/fruits/getOne/1
```

#### Update a fruit
```bash
curl -X PUT http://localhost:8080/fruits/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "Green Apple", "weightKg": 2.0}'
```

#### Delete a fruit
```bash
curl -X DELETE http://localhost:8080/fruits/1
```

---

## Data Model

### Fruit Entity

| Field | Type | Description | Constraints |
|-------|------|-------------|-------------|
| id | Long | Unique identifier | Auto-generated |
| name | String | Fruit name | Not null, unique |
| weightKg | Double | Weight in kilograms | Not null, positive |

### FruitDto

```java
public record FruitDto(
    Long id,
    @NotBlank(message = "Name is required")
    String name,
    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    Double weightKg
) {}
```

---

## Validation

The API automatically validates input data using Bean Validation:

| Field | Validation | Error Message |
|-------|------------|---------------|
| name | @NotBlank | "Name is required" |
| weightKg | @NotNull | "Weight is required" |
| weightKg | @Positive | "Weight must be positive" |

Validation error response example (400 Bad Request):
```json
{
  "timestamp": "2026-03-18T16:30:00",
  "status": 400,
  "message": "Validation Fail",
  "errors": {
    "name": "Name is required",
    "weightKg": "Weight must be positive"
  }
}
```

---

## Error Handling

The API implements a GlobalExceptionHandler that captures and handles exceptions centrally:

| Exception | HTTP Status | Description |
|-----------|-------------|-------------|
| FruitNotFoundException | 404 Not Found | Fruit not found |
| FruitAlreadyExistsException | 409 Conflict | Duplicate fruit name |
| MethodArgumentNotValidException | 400 Bad Request | Validation error |
| Exception | 500 Internal Server Error | Internal error |

404 Response example:
```json
{
  "timestamp": "2026-03-18T16:30:00",
  "status": 404,
  "message": "Not found ID: 999"
}
```

---

## Configuration

### application.properties

```properties
# Application name
spring.application.name=fruit-api-h2

# H2 Datasource
spring.datasource.url=jdbc:h2:mem:fruitdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# H2 Console (development)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Environment Variables

For production, you can configure the database using environment variables:

```properties
spring.datasource.url=${DB_URL:jdbc:h2:mem:fruitdb}
spring.datasource.username=${DB_USER:sa}
spring.datasource.password=${DB_PASSWORD:}
```

---

## Running the Application

### Prerequisites

- Java 21 LTS
- Maven 3.8+

### Development

```bash
# Compile and run
mvn spring-boot:run

# Or run the JAR
mvn clean package
java -jar target/fruit-api-h2-0.0.1-SNAPSHOT.jar
```

### H2 Console

Available at: http://localhost:8080/h2-console

| Field | Value |
|-------|-------|
| JDBC URL | jdbc:h2:mem:fruitdb |
| Username | sa |
| Password | (empty) |

---

## Testing

### Run Tests

```bash
# All tests
mvn test

# Controller tests only
mvn test -Dtest=FruitControllerTest

# Service tests only
mvn test -Dtest=FruitServiceTest
```

### Test Coverage

| Class | Type | Description |
|-------|------|-------------|
| FruitControllerTest | MockMvc | 14 REST endpoint tests |
| FruitServiceTest | Mockito | 10 business logic tests |
| FruitApiH2ApplicationTests | Spring Boot Test | 1 context test |

**Total: 25 tests**

### Test Specifications

| Endpoint | Tests |
|----------|-------|
| POST /fruits | Success, empty name, null weight, negative weight, duplicate |
| GET /fruits/getAll | Empty list, list with data |
| GET /fruits/getOne/{id} | Fruit exists, fruit not found |
| PUT /fruits/{id} | Success, not found, invalid data |
| DELETE /fruits/{id} | Success, not found |

---

## Docker

### Build Image

```bash
docker build -t fruit-api-h2:latest .
```

### Run Container

```bash
docker run -d -p 8080:8080 \
  -e DB_URL=jdbc:h2:mem:fruitdb \
  --name fruit-api fruit-api-h2:latest
```

### Dockerfile (Multi-stage Build)

```dockerfile
# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN ./mvnw dependency:go-offline
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Stage 2: Production
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar fruit-api.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "fruit-api.jar"]
```

Multi-stage build advantages:
- Smaller final image (JRE instead of JDK)
- Only includes compiled JAR, not source code
- Faster builds with dependency caching

---

## License

This project is part of an academic practice from the **S04 T02 N01** course at IT Academy.

---

## Author

Developed as part of the Java/Spring Boot bootcamp.
