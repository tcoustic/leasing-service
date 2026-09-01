# Leasing Evaluation Service

A backend service built with **Spring Boot 4**, **PostgreSQL**, and **Flyway**, designed to handle automated credit and leasing risk evaluation using dynamic debt-to-income (DTI) ratio rules and externalized configuration properties.

---

## Intended Usage & Practice Sandbox

## Intended Usage & Practice Sandbox

This service is intentionally designed to be lightweight, self-contained, and deterministic, making it an ideal local backend sandbox for:

* **Frontend UI Exercises (React / Vue / Svelte / Angular):**
    * Perfect for building mock dashboards, customer onboarding forms, and application tracking tables.
    * Provides real validation error handling (`400 Bad Request` with field constraints) and relational data (`Customer` $\leftrightarrow$ `LeasingApplication`).
* **API Testing & Automation Practice (Postman / RestAssured / Playwright):**
    * Great for practicing endpoint validation, negative test scenarios (invalid DTI ratios, missing fields), and JSON response assertions.
    * Predictable decision rules engine allows for deterministic test data setup and verification.

## Architecture & Design Patterns

* **Layered Architecture:** Clear separation of concerns across Web (`@RestController`), Business (`@Service`), and Persistence (`@Repository`) layers.
* **Declarative Precedence Engine:** Uses Java functional `Optional` pipelines to resolve income hierarchies dynamically (**Application Income** $\rightarrow$ **Customer Profile Income** $\rightarrow$ **Static Fallback Defaults**).
* **Type-Safe External Configuration:** Business logic thresholds and ratios (`leasing.decision.*`) are externalized into `application.yml` and mapped via `@ConfigurationProperties`.
* **Database Versioning:** Managed incrementally using Flyway migrations.

---

## Tech Stack

* **Java 21**
* **Spring Boot 4** (Web, Data JPA, Validation)
* **PostgreSQL & Flyway**
* **Testcontainers & JUnit 5** (Integration testing with ephemeral database containers)
* **Springdoc OpenAPI (Swagger UI)** for interactive API documentation

---

## Running Locally

### Prerequisites
* Java 21 installed
* Docker running (required for PostgreSQL via Docker Compose / Testcontainers)

### 1. Build & Run
```bash
./mvnw spring-boot:run
```

### 2. Run Test Suite
```bash
./mvnw clean test
```

## Interactive API Documentation (Swagger)

Once the application is running, explore and test the endpoints directly via the interactive UI:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON Spec: http://localhost:8080/v3/api-docs

## Example Endpoints

### 1. Create a Customer Profile

```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane.doe@example.com",
    "income": "5000.00"
  }'
  ```
### 2. Submit a Leasing Application

```bash
curl -X POST http://localhost:8080/api/leasing-applications \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "amount": "15000.00",
    "vehicleModel": "VW Beetle"
  }'
```
### 3. Trigger Automated Risk Evaluation

```bash
curl -X POST http://localhost:8080/api/leasing-applications/1/decision
```

