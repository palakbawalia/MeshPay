# MeshPay

A Spring Boot backend demonstrating secure, deferred-settlement payments between devices with no internet access, using a simulated device-to-device mesh relay. Payments are created on a sender's device, encrypted with hybrid RSA + AES-256-GCM, simulated as hopping across several untrusted virtual devices, and finally uploaded by a "bridge" device to this backend — which decrypts, verifies, deduplicates, checks for staleness, and settles the transaction safely.

## Tech Stack

Java, Spring Boot, Spring Security (JWT), Spring Data JPA, PostgreSQL, Redis, Docker

## Running the project

1. Create a `.env` file in the project root with: DB_PASSWORD=your-chosen-db-password &
   JWT_SECRET=a-long-random-string-at-least-32-characters
2. Run: docker-compose up --build
3. The API will be available at `http://localhost:8080`.

## Core features

- Hybrid RSA + AES-256-GCM encryption of payment payloads
- Redis-based idempotency to reject duplicate payment deliveries
- Transactional settlement with optimistic locking to prevent race conditions
- Staleness/replay protection based on payment timestamps
- Simulated mesh relay demonstrating the full offline delivery journey
- JWT-based authentication
- Integration tests covering settlement, idempotency, and staleness scenarios