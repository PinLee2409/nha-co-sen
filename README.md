# Nhà Có Sen (nha-co-sen) - Developer & AI Agent Setup Guide

This document serves as the single source of truth for AI Coding Agents and developers setting up the **Nhà Có Sen** distributed system from scratch, particularly on a **Windows (WSL2 / PowerShell)** environment.

---

## 1. System Architecture & Tech Stack

```
[ Frontend: Next.js (Port 3000) ]
               │
               ▼ HTTP Requests
┌────────────────────────────────────────────────────────┐
│         API Gateway (Port 8080 - WebFlux)              │
└───────────────────────┬────────────────────────────────┘
                        │
       ┌────────────────┼────────────────┐
       ▼                ▼                ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│  Identity &  │ │   Booking    │ │   Payment    │
│ Pet Service  │ │   Service    │ │   Service    │
│ (Port 8081)  │ │ (Port 8082)  │ │ (Port 8083)  │
└──────┬───────┘ └──────┬───────┘ └──────┬───────┘
       │                │                │
       │     Async AMQP │ Events         │
       │                ▼                │
       │       ┌────────────────┐        │
       │       │    RabbitMQ    │        │
       │       │  (Port 5672)   │        │
       │       └────────┬───────┘        │
       │                ▼                │
       │       ┌────────────────┐        │
       │       │  Notification  │        │
       │       │    Service     │        │
       │       │  (Port 8084)   │        │
       │       └────────────────┘        │
       │                                 │
       ▼                                 ▼
┌────────────────────────────────────────────────────────┐
│     Infrastructure (PostgreSQL 16, Redis 7)            │
│  - Service Registry: Eureka Server (Port 8761)         │
└────────────────────────────────────────────────────────┘
```

* **Backend Framework:** Spring Boot 3 / Spring Cloud (`2025.x`), Target Bytecode: **Java 21 (LTS)**.
* **Frontend Framework:** Next.js 16 (App Router), React 19, Tailwind CSS.
* **Infrastructure Services:** PostgreSQL 16 (Alpine), Redis 7, RabbitMQ 3 Management.

---

## 2. Port & Service Registry

| Service | Technology | Port | Database / Broker | Notes |
| :--- | :--- | :---: | :--- | :--- |
| **`discovery-server`** | Spring Cloud Eureka Server | **8761** | None | Must start first. Dashboard at `http://localhost:8761` |
| **`api-gateway`** | Spring Cloud Gateway | **8080** | None | Public entrypoint for Frontend / Clients |
| **`identity-pet-service`** | Spring Boot, JPA, Redis | **8081** | `pawmew_identity_db`, Redis (`6379`) | User auth, roles, pet profiles |
| **`booking-service`** | Spring Boot, JPA, Feign, AMQP | **8082** | `pawmew_booking_db`, RabbitMQ (`5672`) | Booking management |
| **`payment-service`** | Spring Boot, JPA, Flyway, Feign | **8083** | `pawmew_payment_db` | Invoices & transactions |
| **`notification-service`** | Spring Boot, JPA, Flyway, AMQP | **8084** | `pawmew_notification_db`, RabbitMQ (`5672`) | Listens to message queues, stores in-app notifications (no email) |
| **`frontend`** | Next.js, React | **3000** | Calls API Gateway (`8080`) | Web client |
| **PostgreSQL** | Docker (`postgres:16-alpine`) | **5432** | Root: `pawmew-db` (User: `pawmew` / Pass: `123`) | Auto-initializes 4 module DBs via `init-db/init.sql` |
| **RabbitMQ** | Docker (`rabbitmq:3-management`) | **5672** / **15672** | None | Management UI at `http://localhost:15672` (guest/guest) |
| **Redis** | Docker (`redis:7-alpine`) | **6379** | None | Cache store |
| **Redis Commander** | Docker Web GUI | **8085** | Connected to Redis | Web UI at `http://localhost:8085` |

---

## 3. Host Prerequisites (Windows Machine)

Ensure the host machine has the following tools installed and available in `PATH`:
1. **Docker Desktop:** Running with WSL2 integration enabled.
2. **Java Development Kit (JDK):** Version **21** (e.g. Eclipse Temurin 21 or Amazon Corretto 21).
3. **Node.js:** Version **>= 20.x** with `npm`.
4. **Git:** Configured with `core.autocrlf` or honoring repository `.gitattributes`.

---

## 4. Automated Execution Pipeline for AI Agents

When instructing or executing tasks on a freshly cloned repository, run the following phases sequentially:

### Phase 1: Launch Infrastructure Containers
From the repository root (`Web3`):
```bash
# Start Postgres, Redis, RabbitMQ, and Redis Commander in background
docker compose -f docker-compose.infra.yml up -d
```
*Verification Check:* Run `docker compose -f docker-compose.infra.yml ps`. All 4 containers must show state `Up` or `healthy`.

### Phase 2: Compile & Build Backend Modules
From the repository root, enter the backend directory and use the Maven Wrapper:
* On Windows (PowerShell / CMD):
  ```powershell
  cd pawmew
  .\mvnw.cmd clean compile -DskipTests
  ```
* On Linux / Git Bash:
  ```bash
  cd pawmew
  ./mvnw clean compile -DskipTests
  ```
*Expected Output:* `BUILD SUCCESS` across all 7 reactor projects.

### Phase 3: Start Backend Services (Strict Order)
Microservices **MUST** be launched in the following order to avoid connection errors:

1. **Service Registry (Eureka):**
   * Run module: `pawmew/discovery-server`
   * Main class: `com.example.discoveryserver.DiscoveryServerApplication`
   * Wait until log says: `Started DiscoveryServerApplication` and port `8761` is listening.
2. **API Gateway:**
   * Run module: `pawmew/api-gateway`
   * Main class: `com.example.apigateway.ApiGatewayApplication`
   * Runs on port `8080`.
3. **Core Business Microservices:**
   * `identity-pet-service` (`IdentityPetServiceApplication` - Port `8081`)
   * `booking-service` (`BookingServiceApplication` - Port `8082`)
   * `payment-service` (`PaymentServiceApplication` - Port `8083`)
   * `notification-service` (`NotificationServiceApplication` - Port `8084`)

### Phase 4: Start Frontend Client
From the repository root:
```bash
cd frontend
npm install
npm run dev
```
Access UI at `http://localhost:3000`.

---

## 5. Common Troubleshooting & Gotchas on Windows

### 1. Port 5432 Conflict
* **Symptom:** `Error response from daemon: Ports are not available: exposing port TCP 0.0.0.0:5432 -> 0.0.0.0:0: listen tcp 0.0.0.0:5432: bind: address already in use`.
* **Root Cause:** A local native PostgreSQL instance is running as a Windows Service.
* **Resolution:** Open `services.msc` $\rightarrow$ locate `postgresql-x64-<version>` $\rightarrow$ click **Stop**, or run in PowerShell (Admin):
  ```powershell
  Stop-Service postgresql*
  ```

### 2. PowerShell Script Execution Disabled
* **Symptom:** `mvnw.cmd : File ... cannot be loaded because running scripts is disabled on this system`.
* **Resolution:** Run in PowerShell:
  ```powershell
  Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
  ```

### 3. Database Schema Initialization
* If tables or database need a clean reset, wipe the Docker volume and restart:
  ```bash
  docker compose -f docker-compose.infra.yml down -v
  docker compose -f docker-compose.infra.yml up -d
  ```
