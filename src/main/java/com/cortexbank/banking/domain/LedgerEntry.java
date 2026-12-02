package com.cortexbank.banking.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record LedgerEntry(
        UUID id,
        UUID accountId,
        UUID operationId,
        LedgerEntryType operationType,
        LedgerDirection direction,
        Money amount,
        Instant recordedAt) {

    public LedgerEntry {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(operationId, "operationId must not be null");
        Objects.requireNonNull(operationType, "operationType must not be null");
        Objects.requireNonNull(direction, "direction must not be null");
        Objects.requireNonNull(amount, "amount must not be null").requirePositive("amount");
        Objects.requireNonNull(recordedAt, "recordedAt must not be null");
    }
}
