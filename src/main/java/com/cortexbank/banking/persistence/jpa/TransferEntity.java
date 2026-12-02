package com.cortexbank.banking.persistence.jpa;

import com.cortexbank.banking.domain.Money;
import com.cortexbank.banking.domain.Transfer;
import com.cortexbank.banking.domain.TransferStatus;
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
@Table(name = "transfers", schema = "banking")
public class TransferEntity {

    @Id
    private UUID id;

    @Column(name = "source_account_id", nullable = false)
    private UUID sourceAccountId;

    @Column(name = "target_account_id", nullable = false)
    private UUID targetAccountId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "amount", nullable = false, precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable amount;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TransferStatus status;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "rejection_reason", columnDefinition = "text")
    private String rejectionReason;

    protected TransferEntity() {
    }

    public TransferEntity(Transfer transfer) {
        this.id = transfer.getId();
        this.sourceAccountId = transfer.getSourceAccountId();
        this.targetAccountId = transfer.getTargetAccountId();
        this.amount = new MoneyEmbeddable(transfer.getAmount());
        this.requestedAt = transfer.getRequestedAt();
        this.status = transfer.getStatus();
        this.completedAt = transfer.getCompletedAt();
        this.rejectionReason = transfer.getRejectionReason();
    }

    public Transfer toDomain() {
        return Transfer.restore(
                id,
                sourceAccountId,
                targetAccountId,
                amount.toDomain(),
                requestedAt,
                status,
                completedAt,
                rejectionReason);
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
        return amount.toDomain();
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
}
