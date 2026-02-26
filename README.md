# ClusteredData Warehouse

A robust Foreign Exchange deals data warehouse system built with Spring Boot, designed to accept, validate, and persist FX deal details into a PostgreSQL database.

---

## Overview

The ClusteredData Warehouse is a Spring Boot application built for **Bloomberg** that processes Foreign Exchange deals with comprehensive validation, deduplication, and persistence capabilities. The system ensures data integrity while maintaining a **no-rollback policy** — every row imported is saved independently.

### Business Requirements

- Accept FX deal details and persist them into a database
- Validate all deal fields with comprehensive business rules
- Prevent duplicate deal imports (same deal ID)
- No rollback allowed — each deal is processed and saved independently
- Detailed logging and audit trail

---

## Tech Stack

| Category | Technology |
|----------|-----------|
| Language | Java 21 (LTS) |
| Framework | Spring Boot 3.5.0 |
| Persistence | Spring Data JPA |
| Database | PostgreSQL 16 |
| Migrations | Liquibase |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito, AssertJ |
| Documentation | SpringDoc OpenAPI (Swagger) |
| Monitoring | Spring Boot Actuator |
| Containerization | Docker, Docker Compose |
| Code Reduction | Lombok |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/progressoft/clustereddatawarehouse/
│   │   ├── config/
│   │   │   ├── FxDealConfig.java
│   │   │   └── OpenApiConfig.java
│   │   ├── entity/
│   │   │   └── FxDeal.java
│   │   ├── dto/
│   │   │   ├── FxDealCreateRequestDTO.java
│   │   │   └── FxDealResponseDTO.java
│   │   ├── exception/
│   │   │   ├── BusinessViolationException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── mapper/
│   │   │   ├── FxDealMapper.java
│   │   │   └── FxDealMapperImpl.java
│   │   ├── repository/
│   │   │   └── FxDealRepository.java
│   │   ├── service/
│   │   │   ├── CurrencyProvider.java
│   │   │   ├── FxDealService.java
│   │   │   ├── FxDealValidationService.java
│   │   │   └── impl/
│   │   │       ├── FxDealServiceImpl.java
│   │   │       ├── FxDealValidationServiceImpl.java
│   │   │       └── SimpleCurrencyProvider.java
│   │   ├── web/
│   │   │   └── FxDealController.java
│   │   └── ClusteredDataWarehouseApplication.java
│   └── resources/
│       ├── application.properties
│       └── db/changelog/
│           ├── db.changelog-master.xml
│           └── 001-create-fx-deals-table.xml
└── test/
    └── java/com/progressoft/clustereddatawarehouse/
        ├── service/impl/
        │   ├── FxDealServiceImplTest.java
        │   └── FxDealValidationServiceImplTest.java
        └── ClusteredDataWarehouseApplicationTests.java
```

---

## Getting Started

### Prerequisites

- JDK 21 or higher
- Maven 3.8+
- PostgreSQL 16+ running locally
- Docker and Docker Compose (optional, for containerized deployment)

### Database Setup

Connect to PostgreSQL and create the database:

```sql
CREATE DATABASE fx_warehouse;
```

Liquibase will automatically create the required tables on application startup.

### Running Locally

```bash
mvn spring-boot:run
```

The application will start on **http://localhost:8081**.

### Running with Docker

```bash
make up
```

This builds the Docker image, starts PostgreSQL and the Spring Boot application.

### Makefile Commands

```bash
make up      # Start Docker containers
make down    # Stop Docker containers
make test    # Run tests
make clean   # Clean build files and remove volumes
```

---

## API Documentation

### Swagger UI

Access the interactive API documentation at: **http://localhost:8081/swagger-ui.html**

### Endpoints

#### Import a Single FX Deal

```
POST /api/v1/fx-deals
Content-Type: application/json
```

**Request Body:**

```json
{
  "id": "DR123456",
  "fromCurrency": "USD",
  "toCurrency": "EUR",
  "timestamp": "2024-01-01T10:00:00Z",
  "amount": 100000.00
}
```

**Responses:**

| Status | Description |
|--------|-------------|
| `201 Created` | Deal successfully imported |
| `400 Bad Request` | Validation failed (invalid currency, negative amount, etc.) |
| `409 Conflict` | Deal ID already exists |

### Validation Rules

| Field | Rules |
|-------|-------|
| `id` | Required, must be unique across the system |
| `fromCurrency` | Required, valid ISO 4217 code (3 letters), validated against `java.util.Currency` |
| `toCurrency` | Required, valid ISO 4217 code, must differ from `fromCurrency` |
| `amount` | Required, must be a positive number |
| `timestamp` | Required, valid ISO-8601 format, must not be in the future |

---

## Configuration

Key application properties:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fx_warehouse
spring.datasource.username=postgres
spring.datasource.password=123456

spring.jpa.hibernate.ddl-auto=validate
spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.xml

server.port=8081
management.endpoints.web.exposure.include=health,info
```

---

## Testing

### Postman Collection

A ready-to-import Postman collection is included in the repository:

```
Postman_Tests_Collection.json
```

Import it into Postman via **File → Import** to test all API scenarios including valid deals, duplicate detection, invalid currencies, same currency pairs, negative amounts, future timestamps, and missing fields.

### Run Tests

```bash
mvn test
```

### Test Coverage

The project includes **17 unit tests** using the **given/when/then** pattern:

- **FxDealServiceImplTest** — 7 tests covering the service layer (valid import, duplicate detection, validation delegation)
- **FxDealValidationServiceImplTest** — 9 tests covering all validation rules (currency codes, currency pairs, timestamps, amounts)
- **ClusteredDataWarehouseApplicationTests** — Context loading smoke test

---

## Architecture Decisions

- **No rollback policy**: Each deal is validated and persisted independently — no batch transactions
- **Fail-fast validation**: Comprehensive validation at multiple layers (DTO annotations, business rules, global exception handler)
- **Immutable DTOs**: Java records used for request/response data transfer
- **Clean separation**: Clear boundaries between controller, service, repository, and validation layers
- **ISO 4217 validation**: Currency codes validated against Java's built-in `java.util.Currency` class

---

## Monitoring

```
GET /actuator/health    → Application health status
GET /actuator/info      → Application information
```

---

## Author

**Houssam Byoud**
- Email: byoudhoussam@gmail.com
- GitHub: [@HoussamByoud92](https://github.com/HoussamByoud92)
