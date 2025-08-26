# 💳 Virtual Card Issuance Platform

## 🚀 Overview

A **Spring Boot 3** platform for creating and managing virtual cards and transactions.  
It includes **API key security**, **rate limiting**, **scheduled card expiration**, and **Prometheus/Grafana monitoring**.

---

## ⚙️ Features

- Card creation & retrieval
- Transactions: top-up, spend, history
- API Key authentication (`api-key` header)
- Per-API **rate limiting** (Resilience4j)
- Daily **scheduler** to close expired cards
- PostgreSQL with Liquibase migrations
- Logging with AOP
- **Metrics** via Prometheus + Grafana
- **Unit & Integration tests** (Testcontainers for Postgres)

---

## 🛠️ Tech

**Java 21 · Spring Boot 3 · PostgreSQL · Liquibase · Resilience4j · Micrometer · Prometheus · Grafana · Testcontainers · Swagger**

---

## ▶️ Run

### Local

```bash
./gradlew bootRun
```

### Docker

```bash
docker compose up --build
```

## Services:

App → http://localhost:8080

Swagger → http://localhost:8080/swagger-ui.html

Prometheus → http://localhost:9090

Grafana → http://localhost:3000

## 🧪 Tests

### Unit tests

```bash
./gradlew test
```

## Potential improvements and trade-offs
The API key is static now. Better: store keys in DB (or Vault/Secrets Manager) and validate dynamically.

Card number can be encrypted and saved in db accordingly

Event publishers can be implemented in order to send notifications or save logs of the application

There could be more clear validation rules 

Event publishers can be implemented for top up and spend operations for better scaling and integration with other systems

