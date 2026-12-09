# Banking Platform (`bank-demo`)

`bank-demo` is the Banking Platform in Cortex Bank. It owns customer, account, payment, transfer, and ledger data and is built with Spring Boot, PostgreSQL, and Kafka.

## Current status

The pure Java domain and PostgreSQL persistence layers are implemented. Payment and transfer API contracts are defined, but the application services, REST endpoints, Kafka integration, and Transactional Outbox are not yet implemented. The API contract requires an `Idempotency-Key` for mutations; authentication and authorization must be defined before exposing APIs beyond a trusted environment.

## Build and configuration

Run the Maven test suite from the repository root with `mvn clean test`. The application uses `BANKING_DB_URL`, `BANKING_DB_USERNAME`, and `BANKING_DB_PASSWORD` for PostgreSQL configuration. Flyway manages the `banking` schema and Hibernate validates mappings. Tests use H2 in PostgreSQL compatibility mode.

## Shared contracts

The canonical OpenAPI, AsyncAPI, and Avro files live in [`cortex-bank-context/contracts`](https://github.com/lizersaizcabeza/cortex-bank-context/tree/main/contracts) and are released to Maven Central as `io.github.lizersaizcabeza:cortex-bank-contracts`. This repository pins a release in `pom.xml`; Maven resolves it from Maven Central (or the local Maven cache) and extracts Avro schemas to `target/generated-contracts` during `initialize`, before Avro source generation. Do not copy schemas into this repository or fetch them from a mutable branch. The Maven `groupId` is the artifact publishing coordinate; generated Avro classes retain the schema namespace `com.cortexbank.contracts.events`.

## Documentation

- [Event catalog](docs/event-catalog.md) — human-readable event purpose and routing overview; the shared schemas and AsyncAPI are canonical.
- [System architecture and global rules](https://github.com/lizersaizcabeza/cortex-bank-context#cortex-bank) — maintained in the central context repository.
- [Banking REST API (OpenAPI)](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/contracts/rest/openapi.yaml)
- [Banking events (AsyncAPI)](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/contracts/events/asyncapi.yaml)

## License

Apache License 2.0. See [LICENSE](LICENSE).