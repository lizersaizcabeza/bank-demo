# Banking Event Catalog

This page is a human-readable index of the Banking event families and their purpose. It is not a schema or a second event contract: the canonical envelope, payload fields, Kafka channels, and schema types are defined in the shared [AsyncAPI document](https://github.com/lizersaizcabeza/cortex-bank-context/blob/main/contracts/events/asyncapi.yaml) and referenced [Avro schemas](https://github.com/lizersaizcabeza/cortex-bank-context/tree/main/contracts/events).

| Domain | Event family | Purpose | Partition key |
|---|---|---|---|
| Customer | `CustomerCreated`, `CustomerUpdated` | Report changes to customer records without exposing sensitive personal data. | `customerId` |
| Account | `AccountOpened`, `AccountStatusChanged` | Report account creation and lifecycle changes. | `accountId` |
| Payment | `PaymentAuthorized`, `PaymentRejected`, `PaymentCaptured` | Report authorization, rejection, and capture outcomes. | `paymentId` |
| Transfer | `TransferRequested`, `TransferCompleted`, `TransferRejected` | Report transfer request and terminal outcome. | `transferId` |

The ledger has no standalone events in Phase 1; its entries are recorded as part of payment and transfer transactions. Banking publishes domain events through the Transactional Outbox. Partition by the event's aggregate identifier to preserve per-aggregate ordering.