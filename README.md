# Jackpot Service

A jackpot management service: accepts bets, asynchronously credits contributions to the pool via Kafka, and evaluates wins based on configurable rules.

## Stack

- Java 21
- Spring Boot 4.0.6
- Spring Data JPA + H2 (in-memory)
- Apache Kafka
- Docker / Docker Compose

## How It Works
1. **Contribution** — a REST request publishes an event to the `jackpot-bets` topic and immediately returns `202 Accepted`.
2. **Processing** — the consumer reads the event, calculates the contribution amount, and updates the jackpot pool.
3. **Reward** — a separate request checks for a contribution, calculates the win probability, and pays out the current pool on success.

On event processing errors, retry is triggered followed by sending the message to the DLT topic `jackpot-bets-dlt`.

## Pre-seeded Jackpots

On startup, two jackpots are created in the database (`data.sql`):

| ID | Contribution Type | Reward Type | Pool | Contribution | Chance | Limit |
|----|-------------------|-------------|------|--------------|--------|-------|
| 1  | FIXED 10%         | FIXED 5%    | 1000 | 10% of bet   | 5%     | —     |
| 2  | VARIABLE          | VARIABLE    | 1000 | 10% → 0%*    | 1% → 100%* | 10000 |

\* For VARIABLE types, percentages change linearly as the pool grows from its initial value to the limit.

## API

Base URL: `http://localhost:8080/api/v1/jackpot`

### Create Contribution (Async)

```http
POST /contribution
Content-Type: application/json

{
  "betId": 1001,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "jackpotId": 1,
  "betAmount": 50.00
}
```

**Response:** `202 Accepted`

### Evaluate Reward

```http
POST /reward/evaluate
Content-Type: application/json

{
  "betId": 1001,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "jackpotId": 1
}
```

**Response:** `200 OK`

```json
{
  "won": true,
  "rewardAmount": 1005.00
}
```

Repeated calls with the same `betId` + `jackpotId` return the stored result (idempotent).

### curl Example

```bash
# 1. Submit a contribution
curl -X POST http://localhost:8080/api/v1/jackpot/contribution \
  -H "Content-Type: application/json" \
  -d '{
    "betId": 1001,
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "jackpotId": 1,
    "betAmount": 50.00
  }'

# 2. Wait for Kafka processing (1–2 sec), then evaluate reward
curl -X POST http://localhost:8080/api/v1/jackpot/reward/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "betId": 1001,
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "jackpotId": 1
  }'
```

## Getting Started

### Requirements

- Java 21
- Docker and Docker Compose (for the full stack)
- Maven Wrapper (`./mvnw`) — included in the project

### Option 1: Docker Compose (Recommended)

Starts Kafka (KRaft) and the application:

```bash
docker compose up --build
```

The Dockerfile is multi-stage: it builds the JAR and runs it inside the image, so a separate `mvn package` is not required.

Services:

| Service        | Address |
|----------------|---------|
| Application    | http://localhost:8080 |
| Kafka (host)   | localhost:9092 |
| H2 Console     | http://localhost:8080/api/v1/jackpot/h2-console |
| Remote debug   | localhost:5005 |

To stop:

```bash
docker compose down
```

### Remote Debugging (Docker)

The `jackpot` container starts the JVM with JDWP enabled on port `5005`. The app starts immediately (`suspend=n`); attach the debugger at any time.

1. Start the stack:

```bash
docker compose up --build
```

2. In IntelliJ IDEA: **Run → Edit Configurations → + → Remote JVM Debug**
   - Host: `localhost`
   - Port: `5005`
   - Debugger mode: **Attach to remote JVM**

3. Start the debug configuration and set breakpoints in the project source.

The source paths in the IDE must match the code baked into the image (rebuild the container after code changes).

### Option 2: Local from IDE

1. Start Kafka only:

```bash
docker compose up -d kafka
```

2. Run `JackpotApplication` without the `docker` profile.

The application will connect to `localhost:9092` (see `application.yaml`).

### Profiles

| Profile     | Kafka bootstrap | Purpose              |
|-------------|-----------------|----------------------|
| *(default)* | `localhost:9092` | Local development    |
| `docker`    | `kafka:19092`    | Running in container |

In the Docker profile, the internal Kafka listener (`19092`) is used because port `9092` is intended for host access.

## H2 Console

Enabled for viewing data in the dev environment.

| Field    | Value |
|----------|-------|
| URL      | http://localhost:8080/api/v1/jackpot/h2-console |
| JDBC URL | `jdbc:h2:mem:jackpot` |
| User     | `sa` |
| Password | *(empty)* |

## Tests

```bash
./mvnw test
```

The context integration test uses embedded Kafka (`@EmbeddedKafka`). There are **27** tests in total: calculators, services, Kafka components, and controllers.

## Kafka Configuration

| Parameter       | Value |
|-----------------|-------|
| Events topic    | `jackpot-bets` |
| DLT topic       | `jackpot-bets-dlt` |
| Consumer group  | `demoGroup` |
| Retry           | 3 attempts, 1 sec interval |

Topics are created automatically on application startup.
