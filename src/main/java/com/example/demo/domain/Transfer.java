package com.example.demo.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Transfer {

    private final UUID id;
    private final UUID sourceAccountId;
    private final UUID targetAccountId;
    private final Money amount;
    private final Instant requestedAt;
    private TransferStatus status;
    private Instant completedAt;
    private String rejectionReason;

    private Transfer(
            UUID id,
            UUID sourceAccountId,
            UUID targetAccountId,
            Money amount,
            Instant requestedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.sourceAccountId = Objects.requireNonNull(sourceAccountId, "sourceAccountId must not be null");
        this.targetAccountId = Objects.requireNonNull(targetAccountId, "targetAccountId must not be null");
        if (sourceAccountId.equals(targetAccountId)) {
            throw new IllegalArgumentException("source and target accounts must be different");
        }
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        amount.requirePositive("amount");
        this.requestedAt = Objects.requireNonNull(requestedAt, "requestedAt must not be null");
        this.status = TransferStatus.REQUESTED;
    }

    public static Transfer request(
            UUID id,
            UUID sourceAccountId,
            UUID targetAccountId,
            Money amount,
            Instant requestedAt) {
        return new Transfer(id, sourceAccountId, targetAccountId, amount, requestedAt);
    }

    public void complete(Instant completionTime) {
        requireRequested();
        this.completedAt = Objects.requireNonNull(completionTime, "completionTime must not be null");
        this.status = TransferStatus.COMPLETED;
    }

    public void reject(String reason) {
        requireRequested();
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("reason must not be blank");
        }
        this.rejectionReason = reason.trim();
        this.status = TransferStatus.REJECTED;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSourceAccountId() {
        return sourceAccountId;
    }

    public UUID getTargetAccountId() {
        return targetAccountId;
    }

    public Money getAmount() {
        return amount;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Transfer transfer && id.equals(transfer.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    private void requireRequested() {
        if (status != TransferStatus.REQUESTED) {
            throw new IllegalStateException("Only a requested transfer can change its outcome");
        }
    }
}
