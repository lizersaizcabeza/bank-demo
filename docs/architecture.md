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