# Transactions Microservices

This project demonstrates a simple **microservices architecture** using Spring Boot, Docker, and MySQL.

## Services

### 1. Accounts Service
- **Purpose:** Manage user accounts, balances, and transaction history.
- **Endpoints:**
    - `GET /accounts` → List all accounts
    - `POST /accounts` → Create a new account
    - `GET /accounts/{id}` → Get account by ID
    - `GET /accounts/{id}/transactions` → Get transaction history for an account

- **Database:** MySQL (or H2 in-memory for tests)

### 2. Transfer Service
- **Purpose:** Handle money transfers between accounts.
- **Endpoints:**
    - `POST /transfer` → Transfer money between accounts
    - Integrates with `accounts-service` via REST

---
## How to Run

### 1. Build services
```bash

./gradlew clean build

````

### 2. Start with Docker Compose
```bash
docker-compose up --build

```
### 3. Access services
```bash
Accounts Service: http://localhost:8080/accounts

Transfer Service: http://localhost:8085/transfer

Swagger UI:

http://localhost:8080/swagger-ui.html

http://localhost:8085/swagger-ui.html

```


## Getting Started

### Prerequisites
- Java 17
- Spring Boot 3.2.x
- Spring Data JPA / Hibernate
- MySQL 8 / H2 (in-memory)
- Docker & Docker Compose
- Swagger / OpenAPI for API documentation
- JUnit 5 & Mockito for testing

---

### Project Structure
```bash
transactions/
├── accounts-service/
│   ├── src/main/java/com/example/accounts/
│   ├── src/test/java/com/example/accounts/
│   └── build.gradle
├── transfer-service/
│   ├── src/main/java/com/example/transfer/
│   ├── src/test/java/com/example/transfer/
│   └── build.gradle
└── docker-compose.yml

```

### API Endpoints
- GET /accounts → list accounts
- POST /accounts → create account
- GET /accounts/{id}/transactions → transaction history
