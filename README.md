# World Bank - Enterprise Banking API

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue.svg)
![Redis](https://img.shields.io/badge/Redis-Caching%20%26%20Rate%20Limiting-red.svg)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-Event%20Streaming-black.svg)
![Security](https://img.shields.io/badge/Security-JWT%20Auth-blueviolet.svg)

A highly scalable, secure, and resilient RESTful banking API designed to simulate enterprise-level financial operations. Built with a modern Java Spring Boot stack, this project incorporates advanced architectural patterns including event-driven messaging, distributed caching, global rate limiting, and observability.

---

## 🚀 Key Features

### 🏦 Core Banking Operations
* **Account Management**: Create and manage Savings, Current, and Premium accounts.
* **Financial Transactions**: Secure endpoints for Deposits, Withdrawals, and inter-account Transfers.
* **Card Issuance**: Generate and manage linked virtual Debit and Credit cards.
* **Pagination**: High-performance keyset (cursor) pagination for transaction histories and standard offset pagination for large administrative datasets.

### 🔒 Security & Integrity
* **Stateless JWT Authentication**: Secure login mechanism utilizing HttpOnly, Secure cookies to prevent XSS attacks.
* **Role-Based Access Control (RBAC)**: Strict separation of privileges between `USER` and `ADMIN` roles.
* **Concurrency Control**: Prevents race conditions during fund transfers using Optimistic Locking and ordered deadlock prevention strategies.
* **Strict Validation**: Enforced password strength policies and comprehensive DTO validation.

### ⚡ Performance & Resilience
* **Distributed Rate Limiting**: Global API rate limiting (Bucket4j + Redis) to protect against DDoS and brute-force attacks across all instances.
* **Distributed Caching**: Redis-backed caching layer for rapid retrieval of user profiles and account details.
* **Event-Driven Architecture**: Asynchronous processing using Apache Kafka for decoupling heavy tasks like transaction logging and notifications.
* **Circuit Breakers & Retries**: Resilience4j integration to gracefully handle transient failures of external services (e.g., Kafka brokers).

### 📊 Observability & DevOps
* **Database Migrations**: Automated schema version control via Flyway.
* **Health & Metrics**: Spring Boot Actuator integrated with Prometheus for real-time monitoring.
* **Distributed Tracing**: Micrometer and OpenTelemetry configured for distributed request tracing (Zipkin compatible).
* **API Documentation**: Auto-generated Swagger UI / OpenAPI specifications.

---

## 🛠️ Technology Stack

| Category | Technology |
|---|---|
| **Core Framework** | Java 17, Spring Boot 3.3.5 |
| **Database & ORM** | MySQL, Spring Data JPA, Hibernate, Flyway |
| **Caching & Rate Limiting** | Redis, Bucket4j, Spring Data Redis |
| **Messaging & Events** | Apache Kafka |
| **Security** | Spring Security, JSON Web Tokens (JWT) |
| **Resilience** | Resilience4j (Circuit Breaker, Retry) |
| **Monitoring** | Actuator, Micrometer, Prometheus |
| **Documentation** | SpringDoc OpenAPI (Swagger) |

---

## 🏗️ Architecture Overview

The system is designed to be horizontally scalable and deployable to cloud environments (e.g., Render, AWS).

1. **Client Request** → Enters through Spring Security filter chain.
2. **Rate Limit Filter** → Checks Bucket4j rules backed by Redis. Drops request if limits exceeded.
3. **Authentication Filter** → Validates JWT cookie and establishes the `SecurityContext`.
4. **Controller Layer** → Validates DTOs and handles HTTP routing.
5. **Service Layer** → Executes core business logic inside `@Transactional` boundaries. Fetches data from Redis Cache or MySQL database.
6. **Event Producer** → On successful transaction, fires asynchronous events to Kafka topics (`transaction-events`, `account-events`).
7. **Consumers** → Background listeners consume Kafka events for audit logging and notifications.

---

## 🔌 Core Endpoints

### Authentication
* `POST /api/v1/auth/register` - Register a new user
* `POST /api/v1/auth/login` - Authenticate and receive JWT cookie
* `POST /api/v1/auth/logout` - Clear authentication session
* `GET /api/v1/auth/me` - Get current user profile

### Customer Accounts
* `GET /api/v1/accounts/my` - List all accounts owned by user
* `POST /api/v1/accounts/create` - Open a new account
* `POST /api/v1/accounts/transfer` - Transfer funds to another account
* `POST /api/v1/accounts/deposit` - Deposit funds
* `POST /api/v1/accounts/withdraw` - Withdraw funds

### Admin Controls
* `GET /api/v1/admin/accounts/page` - View all global accounts (Paginated)
* `DELETE /api/v1/admin/accounts/delete/{id}` - Terminate an account
* `GET /api/v1/audit` - View paginated system audit logs

---

## ⚙️ Local Setup Instructions

### Prerequisites
* Java 17+
* Maven
* MySQL running on `localhost:3306`
* Redis running on `localhost:6379`
* Kafka running on `localhost:9092`

### 1. Database Setup
Create a local MySQL database named `bank_db`:
```sql
CREATE DATABASE bank_db;
```

### 2. Environment Variables
Copy `.env.example` to `.env` or set the following system environment variables:
```properties
DB_URL=jdbc:mysql://localhost:3306/bank_db
DB_USERNAME=root
DB_PASSWORD=yourpassword
JWT_SECRET=your_super_secret_key_minimum_32_characters
```

### 3. Build and Run
Build the project using Maven:
```bash
./mvnw clean install
```
Run the application:
```bash
./mvnw spring-boot:run
```

### 4. API Documentation
Once the application is running, access the interactive Swagger UI at:
* http://localhost:8080/swagger-ui/index.html

---
*Developed for robust, high-performance financial data processing.*
