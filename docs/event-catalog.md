# Event Catalog — Banking Platform

## Common Envelope
{
  "eventId": "uuid",
  "eventType": "TransferCompleted",
  "eventVersion": "1.0",
  "occurredAt": "2026-11-28T10:15:30Z",
  "correlationId": "uuid",
  "producer": "banking-platform",
  "data": {}
}

## Customer
| Event | When Published | Consumers | Minimum Payload (data) | Partition Key |
|---|---|---|---|---|
| CustomerCreated | After customer creation | Observability | customerId, documentType | customerId |
| CustomerUpdated | After customer update | Observability | customerId, changedFields | customerId |

## Account
| Event | When Published | Consumers | Minimum Payload (data) | Partition Key |
|---|---|---|---|---|
| AccountOpened | After account creation | Observability | accountId, customerId, accountType, currency | accountId |
| AccountStatusChanged | After status change | Observability | accountId, previousStatus, newStatus | accountId |

## Payment
| Event | When Published | Consumers | Minimum Payload (data) | Partition Key |
|---|---|---|---|---|
| PaymentAuthorized | After card authorization | Observability | paymentId, accountId, amount, currency, merchantId | paymentId |
| PaymentRejected | After payment rejection | Observability, AI Engine | paymentId, accountId, amount, currency, rejectionReason | paymentId |
| PaymentCaptured | After payment capture | Observability | paymentId, capturedAmount, currency | paymentId |

## Transfer
| Event | When Published | Consumers | Minimum Payload (data) | Partition Key |
|---|---|---|---|---|
| TransferRequested | After transfer request | Observability | transferId, sourceAccountId, targetAccountId, amount, currency | transferId |
| TransferCompleted | After successful transfer | Observability, AI Engine | transferId, sourceAccountId, targetAccountId, amount, currency | transferId |
| TransferRejected | After transfer rejection | Observability, AI Engine | transferId, rejectionReason | transferId |

## Ledger
No own events in Phase 1. Ledger records movements within Payment/Transfer transactions. Traceability is covered by the originating operation event.

## Design Notes
- Do not include sensitive personal data (such as document numbers) in event payloads. Keep it in Banking; consumers receive only the IDs and metadata they need.
- Partition key is always the root entity ID to guarantee order per entity.
- Monetary values in Avro events are decimal strings paired with an ISO 4217 currency code; do not encode financial amounts as binary floating-point numbers.
- All events published via Transactional Outbox.