# LogiTrack

Asynchronous microservices pipeline that simulates a BPM-style process workflow with built-in incident-handling practice — REST API, message queue, async worker, and database state reconciliation.

A client submits a process through the process manager service, the request is persisted in PostgreSQL and published to Kafka, a worker service consumes the event and reports the result back through a second Kafka topic, and the process manager updates the database accordingly.

## Tech stack

Java 17 · Spring Boot 3 · Apache Kafka (KRaft) · PostgreSQL 16 · Docker / Docker Compose · JUnit 5 + Mockito

## Architecture

```
Client
  │ POST /api/v1/processes
  ▼
process-manager-service ──► PostgreSQL (persist, status=PENDING)
  │
  │ publish
  ▼
Kafka: process-events
  │
  │ consume
  ▼
worker-service (simulates ~2s of work)
  │
  │ publish result
  ▼
Kafka: process-results
  │
  │ consume
  ▼
process-manager-service ──► PostgreSQL (update status: COMPLETED / FAILED)
```

On repeated failure, messages are routed to a dead-letter topic (`process-events-dlt`) instead of retrying forever.

## Prerequisites

- Docker Desktop with Docker Compose v2, **or**
- Java 17, Maven, and local PostgreSQL + Kafka instances

## Run with Docker Compose

1. From the project root, copy the example environment file:
   ```bash
   cp .env.example .env
   ```
2. Start the stack:
   ```bash
   docker compose up --build
   ```
3. process-manager-service is available at `http://localhost:8081`
4. worker-service has no HTTP port — it runs in the background as a Kafka consumer only

## Example requests

Create a process:
```bash
curl -X POST http://localhost:8081/api/v1/processes \
  -H "Content-Type: application/json" \
  -d '{"processType":"invoice"}'
```

Fetch all processes:
```bash
curl http://localhost:8081/api/v1/processes
```

Fetch processes filtered by status:
```bash
curl http://localhost:8081/api/v1/processes?status=PENDING
```

Fetch one process by id:
```bash
curl http://localhost:8081/api/v1/processes/{id}
```

Trigger the failure path (used to test the retry/DLT flow):
```bash
curl -X POST http://localhost:8081/api/v1/processes \
  -H "Content-Type: application/json" \
  -d '{"processType":"FAIL_TEST"}'
```

## How to read the logs

```bash
docker compose logs -f process-manager-service worker-service
```

**Happy path** — after a POST, look for:
- `process-manager-service`: a log line confirming the event was published to `process-events`
- `worker-service`: `[WORKER] Received process event for ID: ...`, followed roughly 2 seconds later by the result being published to `process-results`
- `process-manager-service` again: the `ProcessResultListener` picking up the result and updating the row

Confirm the status actually changed with a follow-up `GET /api/v1/processes/{id}` — it should move from `PENDING` to `COMPLETED`.

**Failure path** — with `processType: "FAIL_TEST"`, the worker throws after publishing a `FAILED` result. Watch for repeated retry attempts (3 retries with backoff) and, once exhausted, a log line indicating the message was sent to the dead-letter topic `process-events-dlt`.

## Tests

```bash
cd process-manager-service && mvn test
cd worker-service && mvn test
```