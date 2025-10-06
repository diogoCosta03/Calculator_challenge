# Calculator REST API

A multi-module Spring Boot application providing RESTful calculator operations with Apache Kafka for inter-module communication.

## Project Overview

This project implements a distributed calculator system where REST endpoints communicate with a calculation service through Apache Kafka message queues. The system is designed to demonstrate microservices architecture patterns with asynchronous message processing.

## Repository Structure

```swift
calculator-app/
├── core/
│   ├── src/
│   │   ├── main/java/...      # Core business logic and DTOs (CalcRequest, CalcResponse, CalculatorService)
│   │   └── test/java/...      # Unit tests for core logic
│   └── pom.xml
│
├── calculator/
│   ├── src/
│   │   ├── main/java/...      # Kafka consumer, processing logic, and response producer
│   │   └── test/java/...      # Unit tests for calculator module
│   └── pom.xml
│
├── rest/
│   ├── src/
│   │   ├── main/java/...      # REST controllers, Kafka producer/consumer, async handling
│   │   └── test/java/...      # Unit and integration tests for REST API
│   └── pom.xml
│
├── docker-compose.yml         # Defines services: Kafka, Zookeeper, REST API, Calculator
├── pom.xml                    # Parent Maven configuration
└── README.md                  # Project documentation

```

## Features

- RESTful API with GET endpoints for arithmetic operations
- Support for arbitrary precision decimal numbers using BigDecimal
- Asynchronous request-response pattern via Apache Kafka
- Dockerized deployment with Docker Compose
- Comprehensive unit tests for all modules (TDD approach)
- Request correlation with unique identifiers
- Structured logging with SLF4J



## Technology Stack

- **Java 17**
- **Spring Boot 3.3.4**
- **Apache Kafka** (with Zookeeper)
- **Maven** (multi-module project)
- **Docker & Docker Compose**
- **JUnit 5 & Mockito** (testing framework)

## System Architecture

### Communication Flow

1. Client sends **HTTP GET** request to the REST API  
2. **REST module** creates a unique **request ID (UUID)** and publishes a `CalcRequest` to Kafka topic **`calc-requests`**  
3. **Calculator module** consumes the request message from Kafka  
4. **Calculator module** performs the arithmetic operation using the **Core library**  
5. **Calculator module** publishes a `CalcResponse` to Kafka topic **`calc-responses`**  
6. **REST module** consumes the response, matches it using the same **request ID**, and returns the HTTP response to the client  

---

## Module Descriptions

### Core — Shared business logic library
- Contains domain models / DTOs (`CalcRequest`, `CalcResponse`), the `CalculatorService` using `BigDecimal`, and any validation/utility code.
- No web or Kafka dependencies — simple, unit-testable Java module.

### Calculator — Kafka consumer / processing worker
- Consumes `calc-requests`, calls `CalculatorService` (from Core) to compute, and publishes results to `calc-responses`.
- Handles computation errors and sets response status accordingly.

### REST — API gateway / client-facing service
- Exposes RESTful endpoints for arithmetic operations, builds `CalcRequest` messages, publishes to `calc-requests`, waits for correlated `CalcResponse`, and returns HTTP results (with `X-Request-Id` header).
- Responsible for request validation, logging and translating error cases into HTTP status codes.

---

## Kafka Topics

| Topic | Direction | Description |
|--------|------------|-------------|
| `calc-requests` | REST → Calculator | Carries calculation requests from REST API to Calculator service |
| `calc-responses` | Calculator → REST | Carries calculation results back from Calculator service to REST API |

---

## Request-Response Pattern

The system implements an **asynchronous request-response** pattern using **correlation IDs (UUIDs)**:

- Each calculation request is assigned a **unique request ID**  
- The **ID** is used as the **Kafka message key**  
- The **REST service** maintains a map of `CompletableFuture`s waiting for responses  
- When a `CalcResponse` with a matching key arrives, the corresponding future is completed  
- The REST service returns the response to the HTTP client  

**Timeout Handling**
- Each REST request has a **5-second timeout**  
- If no response is received within the timeout window, an error is returned to the client with status `ERROR`

## Building the Project

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
### Local Build
```bash
# Build all modules
mvn clean package

# Run tests (TDD validation)
mvn test

# Skip tests during build
mvn clean package -DskipTests
```

## Running the application

### Using Docker Compose

```bash
docker-compose up --build

# Stop all services
docker-compose down
```

## API Endpoints
Base URL: http://localhost:8080/api/calculator

### Operations

#### Addition
```bash
GET /sum?a={number}&b={number}
```

#### Subtraction
```bash
GET /subtract?a={number}&b={number}
```

#### Multiplication
```bash
GET /multiply?a={number}&b={number}
```

#### Division
```bash
GET /divide?a={number}&b={number}
```

#### Response Format
```json
{
  "result": 15,
  "status": "SUCCESS",
  "operation": "add"
}
```

## Testing the API
### Using curl
```bash
# Addition
curl "http://localhost:8080/api/calculator/sum?a=10&b=5"

# Subtraction
curl "http://localhost:8080/api/calculator/subtract?a=20&b=8"

# Multiplication
curl "http://localhost:8080/api/calculator/multiply?a=7&b=6"

# Division
curl "http://localhost:8080/api/calculator/divide?a=100&b=4"

# Division by zero (error case)
curl "http://localhost:8080/api/calculator/divide?a=10&b=0"
```
## Troubleshooting

### Kafka Connection Issues

```bash
# Check if Kafka is running
docker ps | grep kafka

# Check Kafka logs
docker logs kafka

# Verify topics exist
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092
```
### Service Logs
```bash
# View REST service logs
docker logs rest-service

# View Calculator service logs
docker logs calculator-service

# Follow logs in real-time
docker logs -f [service name]
```
## Testing

The project was developed using Test-Driven Development (TDD), ensuring all features are thoroughly tested before implementation. Unit tests cover all business logic, Kafka integration, and REST endpoints.

### Running tests
```bash
# All tests
mvn test

# Specific module
mvn test -pl core
mvn test -pl calculator
mvn test -pl rest
```

## Error Handling

The API gracefully handles different error scenarios to ensure stability and clarity for clients:

| Scenario | HTTP Status | Description |
|-----------|--------------|-------------|
| **Missing parameters** | `400 Bad Request` | One or more operands are missing from the request |
| **Division by zero** | `500 Internal Server Error` | Calculator service detects division by zero and returns an `ERROR` status |
| **Timeout** | `500 Internal Server Error` | REST service did not receive a response from Kafka within **5 seconds** |
| **Invalid operations** | `500 Internal Server Error` | Operation name is not one of: `add`, `subtract`, `multiply`, or `divide` |

---

## Logging

The system uses **SLF4J** with the default **Spring Boot logging** setup.

| Log Level | Purpose |
|------------|----------|
| **INFO** | Tracks normal application flow — received requests, processed responses, Kafka message exchanges |
| **ERROR** | Captures exceptions, failed calculations, and timeout events |

Each log entry includes contextual information such as:
- Operation type (e.g., `add`, `divide`)
- Operands (`a`, `b`)
- Result or error message

## Development Methodology

This project was developed following **Test-Driven Development (TDD)** principles to ensure reliability, maintainability, and clean design from the beginning.

### TDD Workflow

1. **Write failing tests first** — Define expected behavior before implementation.  
2. **Implement minimal code** — Write only the code needed to make the test pass.  
3. **Refactor** — Improve structure and readability while keeping all tests green.  
4. **Repeat** — Apply this cycle for each new feature or bug fix.

### Benefits Achieved

- **High test coverage** from the start of development  
- **Cleaner and more maintainable codebase** due to continuous refactoring  
- **Reduced bugs** and faster debugging cycles  
- **Better API design**, validated from the test perspective before coding logic  

