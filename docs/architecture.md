# Architecture

## Overview
Three deployable applications with a clear separation of concerns: Banking (business logic), Observability (incident detection), and AI Engine (scenario generation and analysis). Communication via Kafka (async) and REST (sync).

## 01 Banking Platform
Stack: Spring Boot, PostgreSQL, Kafka.
Modules: Customer, Account, Payment, Transfer, Ledger.
Pattern: Transactional Outbox for reliable event publishing.

## 02 Observability Platform
Stack: Spring Boot, PostgreSQL, Kafka.
Modules: Source Management, Ingestion, Processing, Detection, Incident Management, Notifications.
Detection is deterministic (rules, thresholds, time windows). No AI here.

## 03 AI & Scenario Engine
Stack: Spring Boot, Spring AI, PostgreSQL.
Modules: Scenario Management, Execution, Planner, Incident Analysis, Knowledge Retrieval.
Generates structured scenarios from natural language. Analyzes incidents.

## Communication
- REST: AI Engine -> Banking (execute scenarios), AI Engine -> Observability (query incidents).
- Kafka: Banking -> Observability (business events), Observability -> AI Engine (analysis requests), AI Engine -> Observability (analysis results).

## Kafka Topics
- banking.events
- observability.logs
- observability.incidents
- ai.analysis.requests
- ai.analysis.results
- ai.scenarios.commands

## Persistence
PostgreSQL as primary datastore (separate schemas per app, JSONB for variable event payloads). Redis in Phase 2. MongoDB eliminated.

## Banking Data and REST API Decisions

These are the agreed API boundaries. Domain classes stay independent from persistence and web frameworks; JPA mappings and REST controllers are implemented in separate layers.

- Customer and account records are baseline data. Banking may query them through internal, query-only repositories; there are no customer or account REST endpoints for scenario execution.
- Accounts cannot be closed with a non-zero balance, and a closed account cannot be reopened.
- Payment and transfer APIs expose domain operations and queries, not generic CRUD. Recorded operations cannot be arbitrarily edited or deleted.
- A transfer is validated and executed synchronously in a single REST request. Its business outcome is completed or rejected.
- Persist the transfer outcome and its outbox event in the same PostgreSQL transaction. On success, also commit account balance changes and ledger entries in that transaction; a rejected transfer does not move funds. Kafka publication is asynchronous from the outbox.
- A business rejection is a normal operation outcome, not a dead-letter event. DLQs are reserved for Kafka messages that a consumer cannot process after retries.
- The ledger is internal and has no REST API.

Implementation sequence for the Banking domain:
1. Pure Java domain entities and their invariants.
2. PostgreSQL persistence mappings, migrations, and repositories.
3. Define and review the OpenAPI contract for payment and transfer operations.
4. Implement application services and REST controllers against the agreed contract, including idempotent command handling and the Transactional Outbox.

The canonical REST contract is [OpenAPI](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/contracts/rest/openapi.yaml), and the Kafka channel/message contract is [AsyncAPI](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/contracts/events/asyncapi.yaml). Payment authorization reserves available funds without debiting the account; capture normally charges the full authorized amount, but can charge a smaller final amount once and release the unused reservation. Synchronous transfers execute in one request. Business rejections are recorded domain outcomes, not HTTP failures. Idempotency keys are required for every mutation. The authorization expiry and reservation-release policy must be decided before implementation. Authentication and authorization remain an explicit prerequisite before external exposure.

Domain modeling uses identity-bearing entity classes to enforce their own invariants and state transitions, and records for immutable value objects. Services will coordinate behavior across entities; factories are reserved for complex object creation.

## Persistence Layer

- The Java base package is `com.cortexbank.banking`; generated Avro classes retain the namespace specified by their shared event contracts.
- JPA persistence entities are separate from pure domain entities. Repository adapters translate between the two, and domain repository ports expose only the operations needed by the application.
- PostgreSQL is the runtime database. Flyway applies versioned SQL migrations in the `banking` schema; Hibernate validates mappings and does not create or alter the schema.
- Customer records are query-only through the customer repository. Accounts support internal reads and saves for balance/state changes; transfer processing can request pessimistic locks and should acquire multiple account locks in UUID order. Payment and transfer repositories can record rejected attempts even when an account ID is unknown. The ledger repository exposes append/read operations without deletes.
- Payment authorization/capture requires account support for reserving available funds separately from the booked balance. This is not yet implemented in the current Account domain or schema and must be designed with the application service and migration before payment endpoints are built.
- Configure runtime connection using `BANKING_DB_URL`, `BANKING_DB_USERNAME`, and `BANKING_DB_PASSWORD`. Tests use H2 in PostgreSQL compatibility mode and run the same Flyway migration.

## Technical Observability
Prometheus, Grafana, Loki, Tempo, OpenTelemetry Collector.

## Deployment
Local: Docker Compose. Cloud: AWS (ECS Fargate, RDS, Terraform). No AWS+Azure simultaneously.

## Roadmap
1. Banking Platform (events + Outbox)
2. Kafka integration
3. Observability Platform
4. AI & Scenario Engine
5. Full observability stack
6. Cloud deployment

## Architectural Decision
Banking and Observability are modular monoliths, NOT microservices per module. They communicate as distributed components.