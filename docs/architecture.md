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

These are the agreed API boundaries. This branch is for pure domain entities; database mappings, repositories, and REST controllers are separate implementation steps.

- Customer and account records are baseline data. Banking may query them through internal, query-only repositories; there are no customer or account REST endpoints for scenario execution.
- Accounts cannot be closed with a non-zero balance, and a closed account cannot be reopened.
- Payment and transfer APIs expose domain operations and queries, not generic CRUD. Recorded operations cannot be arbitrarily edited or deleted.
- A transfer is validated and executed synchronously in a single REST request. Its business outcome is completed or rejected.
- Persist the transfer outcome and its outbox event in the same PostgreSQL transaction. On success, also commit account balance changes and ledger entries in that transaction; a rejected transfer does not move funds. Kafka publication is asynchronous from the outbox.
- A business rejection is a normal operation outcome, not a dead-letter event. DLQs are reserved for Kafka messages that a consumer cannot process after retries.
- The ledger is internal and has no REST API.

Implementation sequence for the Banking domain:
1. Pure Java domain entities and their invariants.
2. PostgreSQL persistence mappings and repositories.
3. REST API contracts and controllers for payment and transfer operations.

Domain modeling uses identity-bearing entity classes to enforce their own invariants and state transitions, and records for immutable value objects. Services will coordinate behavior across entities; factories are reserved for complex object creation.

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