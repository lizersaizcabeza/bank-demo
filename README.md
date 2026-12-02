# Banking Platform

API-First distributed banking platform built with Spring Boot, PostgreSQL, and Kafka. It contains pure banking domain models, PostgreSQL persistence, Avro event schemas, and architecture contracts for the Cortex Bank applications.

## Original Description
# Bank Demo
This is a demo project for a banking platform.

## Structure
.
├── docs/
│   ├── architecture.md
│   ├── event-catalog.md
│   └── asyncapi.yaml
├── src/
├── pom.xml
└── README.md

## Documentation
- [Architecture](docs/architecture.md)
- [Event Catalog](docs/event-catalog.md)
- [AsyncAPI](docs/asyncapi.yaml)

## Database configuration

The application connects to PostgreSQL using `BANKING_DB_URL`, `BANKING_DB_USERNAME`, and `BANKING_DB_PASSWORD`. Flyway applies migrations to the `banking` schema; Hibernate validates the mappings at startup. Tests use an in-memory H2 database in PostgreSQL compatibility mode.

## Status
Domain entities and the persistence layer are implemented. Application services, REST endpoints, and the Transactional Outbox remain future steps.

## License
Apache License 2.0. See LICENSE.