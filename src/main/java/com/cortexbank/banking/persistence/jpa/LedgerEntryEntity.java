package com.cortexbank.banking.persistence.jpa;

import com.cortexbank.banking.domain.LedgerDirection;
import com.cortexbank.banking.domain.LedgerEntry;
import com.cortexbank.banking.domain.LedgerEntryType;
import com.cortexbank.banking.domain.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ledger_entries", schema = "banking")
public class LedgerEntryEntity {

    @Id
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "operation_id", nullable = false)
    private UUID operationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false, length = 32)
    private LedgerEntryType operationType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private LedgerDirection direction;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "amount", nullable = false, precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable amount;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    protected LedgerEntryEntity() {
    }

    public LedgerEntryEntity(LedgerEntry entry) {
        this.id = entry.id();
        this.accountId = entry.accountId();
        this.operationId = entry.operationId();
        this.operationType = entry.operationType();
        this.direction = entry.direction();
        this.amount = new MoneyEmbeddable(entry.amount());
        this.recordedAt = entry.recordedAt();
    }

    public LedgerEntry toDomain() {
        return new LedgerEntry(id, accountId, operationId, operationType, direction, amount.toDomain(), recordedAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public UUID getOperationId() {
        return operationId;
    }

    public LedgerEntryType getOperationType() {
        return operationType;
    }

    public LedgerDirection getDirection() {
        return direction;
    }

    public Money getAmount() {
        return amount.toDomain();
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
