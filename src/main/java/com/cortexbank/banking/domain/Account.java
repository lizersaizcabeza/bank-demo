package com.cortexbank.banking.domain;

import java.util.Objects;
import java.util.UUID;

public final class Account {

    private final UUID id;
    private final UUID customerId;
    private final AccountType type;
    private AccountStatus status;
    private Money balance;

    public Account(UUID id, UUID customerId, AccountType type, AccountStatus status, Money balance) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.balance = Objects.requireNonNull(balance, "balance must not be null");
    }

    public void debit(Money amount) {
        requireActive();
        requirePositive(amount);
        if (balance.isLessThan(amount)) {
            throw new IllegalStateException("Insufficient funds");
        }
        balance = balance.subtract(amount);
    }

    public void credit(Money amount) {
        requireActive();
        requirePositive(amount);
        balance = balance.add(amount);
    }

    public void changeStatus(AccountStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus must not be null");
        if (status == AccountStatus.CLOSED && newStatus != AccountStatus.CLOSED) {
            throw new IllegalStateException("A closed account cannot be reopened");
        }
        if (newStatus == AccountStatus.CLOSED && !balance.isZero()) {
            throw new IllegalStateException("An account with a non-zero balance cannot be closed");
        }
        status = newStatus;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public AccountType getType() {
        return type;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Money getBalance() {
        return balance;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Account account && id.equals(account.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    private void requireActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
    }

    private static void requirePositive(Money amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        amount.requirePositive("amount");
    }
}
