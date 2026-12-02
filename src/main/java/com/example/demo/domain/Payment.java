package com.example.demo.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Payment {

    private final UUID id;
    private final UUID accountId;
    private final Money amount;
    private final String merchantId;
    private final Instant createdAt;
    private PaymentStatus status;
    private Money capturedAmount;
    private String rejectionReason;
    private Instant capturedAt;

    private Payment(
            UUID id,
            UUID accountId,
            Money amount,
            String merchantId,
            Instant createdAt,
            PaymentStatus status,
            Money capturedAmount,
            String rejectionReason) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.accountId = Objects.requireNonNull(accountId, "accountId must not be null");
        this.amount = requirePositive(amount, "amount");
        if (merchantId == null || merchantId.isBlank()) {
            throw new IllegalArgumentException("merchantId must not be blank");
        }
        this.merchantId = merchantId.trim();
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.capturedAmount = Objects.requireNonNull(capturedAmount, "capturedAmount must not be null");
        if (!this.amount.currency().equals(this.capturedAmount.currency())) {
            throw new IllegalArgumentException("capturedAmount currency must match amount currency");
        }
        if (this.amount.isLessThan(this.capturedAmount)) {
            throw new IllegalArgumentException("capturedAmount must not exceed amount");
        }
        if (status == PaymentStatus.REJECTED && (rejectionReason == null || rejectionReason.isBlank())) {
            throw new IllegalArgumentException("rejectionReason must not be blank for a rejected payment");
        }
        this.rejectionReason = rejectionReason;
    }

    public static Payment authorize(UUID id, UUID accountId, Money amount, String merchantId, Instant authorizedAt) {
        Money positiveAmount = requirePositive(amount, "amount");
        return new Payment(
                id,
                accountId,
                positiveAmount,
                merchantId,
                authorizedAt,
                PaymentStatus.AUTHORIZED,
                new Money(BigDecimal.ZERO, positiveAmount.currency()),
                null);
    }

    public static Payment reject(
            UUID id,
            UUID accountId,
            Money amount,
            String merchantId,
            String rejectionReason,
            Instant rejectedAt) {
        Money positiveAmount = requirePositive(amount, "amount");
        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException("rejectionReason must not be blank");
        }
        Payment payment = new Payment(
                id,
                accountId,
                positiveAmount,
                merchantId,
                rejectedAt,
                PaymentStatus.REJECTED,
                new Money(BigDecimal.ZERO, positiveAmount.currency()),
                rejectionReason.trim());
        return payment;
    }

    public void capture(Money amountToCapture, Instant captureTime) {
        if (status != PaymentStatus.AUTHORIZED) {
            throw new IllegalStateException("Only an authorized payment can be captured");
        }
        Money positiveCapture = requirePositive(amountToCapture, "amountToCapture");
        if (amount.isLessThan(positiveCapture)) {
            throw new IllegalArgumentException("capture amount exceeds the authorized amount");
        }
        this.capturedAmount = positiveCapture;
        this.capturedAt = Objects.requireNonNull(captureTime, "captureTime must not be null");
        this.status = PaymentStatus.CAPTURED;
    }

    public UUID getId() {
        return id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public Money getAmount() {
        return amount;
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
        return capturedAmount;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Payment payment && id.equals(payment.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    private static Money requirePositive(Money amount, String fieldName) {
        Objects.requireNonNull(amount, fieldName + " must not be null");
        amount.requirePositive(fieldName);
        return amount;
    }
}
