# Transactions Microservices

This project demonstrates a simple **microservices architecture** using Spring Boot, Docker, and MySQL.

## Services

- **accounts-service**  
  Manages user accounts and balances (MySQL backend).

- **transfer-service**  
  Handles money transfers between accounts (calls `accounts-service` via REST).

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

###  4. Tech Stack
```bash
Java 17

Spring Boot 3.2.x

MySQL 8

Docker & Docker Compose

Swagger (springdoc-openapi
