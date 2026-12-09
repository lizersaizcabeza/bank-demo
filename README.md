# Banking Platform

API-First distributed banking platform built with Spring Boot, PostgreSQL, and Kafka. It contains pure banking domain models, PostgreSQL persistence, Avro event schemas, and architecture contracts for the Cortex Bank applications.

## Original Description
# Bank Demo
This is a demo project for a banking platform.

## Structure
.
├── docs/
│   ├── architecture.md
│   └── event-catalog.md
├── src/
├── pom.xml
└── README.md

## Documentation
- [Architecture](docs/architecture.md)
- [Event Catalog](docs/event-catalog.md)
- [AsyncAPI event channels](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/contracts/events/asyncapi.yaml)
- [Banking REST API (OpenAPI)](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/contracts/rest/openapi.yaml)

## Shared contracts

The canonical OpenAPI, AsyncAPI, and Avro contracts are maintained in `cortex-bank-context` and published to Maven Central as `io.github.lizersaizcabeza:cortex-bank-contracts`. This project pins the released artifact version in `pom.xml`; Maven extracts its Avro schemas under `target/generated-contracts` during `initialize` before the Avro plugin generates Java sources. No local schema copies are maintained. The Maven `groupId` identifies the publishing namespace only; generated Avro classes keep the schemas' `com.cortexbank.contracts.events` namespace.

## Database configuration

The application connects to PostgreSQL using `BANKING_DB_URL`, `BANKING_DB_USERNAME`, and `BANKING_DB_PASSWORD`. Flyway applies migrations to the `banking` schema; Hibernate validates the mappings at startup. Tests use an in-memory H2 database in PostgreSQL compatibility mode.

## Status
The domain and PostgreSQL persistence layers are implemented. The payment and transfer API contract is defined in OpenAPI; application services, REST endpoints, and the Transactional Outbox remain future implementation steps. The contract requires an Idempotency-Key for mutation requests. Authentication and authorization must be defined before the API is exposed beyond a trusted environment.

## License
Apache License 2.0. See LICENSE.