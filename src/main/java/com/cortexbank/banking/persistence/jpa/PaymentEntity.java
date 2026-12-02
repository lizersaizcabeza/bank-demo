package com.cortexbank.banking.persistence.jpa;

import com.cortexbank.banking.domain.Money;
import com.cortexbank.banking.domain.Payment;
import com.cortexbank.banking.domain.PaymentStatus;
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
@Table(name = "payments", schema = "banking")
public class PaymentEntity {

    @Id
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "amount", nullable = false, precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable amount;

    @Column(name = "merchant_id", nullable = false, columnDefinition = "text")
    private String merchantId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentStatus status;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "captured_amount", nullable = false, precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "captured_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable capturedAmount;

    @Column(name = "rejection_reason", columnDefinition = "text")
    private String rejectionReason;

    @Column(name = "captured_at")
    private Instant capturedAt;

    protected PaymentEntity() {
    }

    public PaymentEntity(Payment payment) {
        this.id = payment.getId();
        this.accountId = payment.getAccountId();
        this.amount = new MoneyEmbeddable(payment.getAmount());
        this.merchantId = payment.getMerchantId();
        this.createdAt = payment.getCreatedAt();
        this.status = payment.getStatus();
        this.capturedAmount = new MoneyEmbeddable(payment.getCapturedAmount());
        this.rejectionReason = payment.getRejectionReason();
        this.capturedAt = payment.getCapturedAt();
    }

    public Payment toDomain() {
        return Payment.restore(
                id,
                accountId,
                amount.toDomain(),
                merchantId,
                createdAt,
                status,
                capturedAmount.toDomain(),
                rejectionReason,
                capturedAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public Money getAmount() {
        return amount.toDomain();
    }

    public String getMerchantId() {
        return merchantId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Money getCapturedAmount() {
        return capturedAmount.toDomain();
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }
}
