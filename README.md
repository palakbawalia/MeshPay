# MeshPay — Offline Payment Settlement System

MeshPay is a Java Spring Boot backend that demonstrates secure offline payment delivery and deferred transaction settlement using a simulated device-to-device mesh network.

The project addresses payment delivery in environments with limited or no internet connectivity, while demonstrating encryption, duplicate transaction prevention and secure settlement.

## Problem Statement

Traditional digital payment systems depend on internet connectivity. MeshPay explores an alternative approach where encrypted payment requests can travel through intermediate devices until they reach an internet-connected bridge device.

## How It Works

1. The sender creates a payment request.
2. The payment payload is encrypted using hybrid RSA and AES-256-GCM encryption.
3. The encrypted payload travels through simulated mesh devices.
4. A bridge device forwards the payment to the backend.
5. The backend decrypts and validates the payment.
6. Redis-based idempotency prevents duplicate processing.
7. Valid transactions are settled in the database.

## Core Features

- **Hybrid Encryption:** RSA and AES-256-GCM encryption for payment payloads.
- **Idempotency:** Redis-based duplicate payment prevention.
- **Transaction Management:** Transactional settlement with optimistic locking.
- **Replay Protection:** Timestamp-based staleness validation.
- **Mesh Network Simulation:** Simulated offline device-to-device payment delivery.
- **Authentication:** JWT-based authentication using Spring Security.
- **Integration Testing:** Tests covering settlement, idempotency and staleness scenarios.
- **Containerization:** Docker-based application setup.

## Tech Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot |
| Authentication | Spring Security, JWT |
| Database | PostgreSQL |
| Caching and Idempotency | Redis |
| ORM | Spring Data JPA |
| Encryption | RSA, AES-256-GCM |
| Build Tool | Maven |
| Testing | JUnit |
| Containerization | Docker, Docker Compose |

## Getting Started

### Prerequisites

- Java
- Docker and Docker Compose
- Git

### Installation

Clone the repository:

```bash
git clone https://github.com/palakbawalia/MeshPay.git
cd MeshPay
```

Create a `.env` file in the project root:

```env
DB_PASSWORD=your-chosen-db-password
JWT_SECRET=your-long-random-secret-at-least-32-bytes
```

Start the application:

```bash
docker compose up --build
```

The backend API will be available at:

```text
http://localhost:8080
```

## Key Technical Concepts

- REST API development
- Backend system design
- Secure data transmission
- Database transaction management
- Concurrency control
- Distributed system concepts
- Duplicate transaction prevention
- Exception handling
- Integration testing

## Security Disclaimer

MeshPay is a proof-of-concept project intended for educational and demonstration purposes. The mesh network is simulated, and the authentication system uses demo credentials.

It is not intended for production use or real financial transactions.
