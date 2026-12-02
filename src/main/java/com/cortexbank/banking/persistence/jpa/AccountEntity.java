package com.cortexbank.banking.persistence.jpa;

import com.cortexbank.banking.domain.Account;
import com.cortexbank.banking.domain.AccountStatus;
import com.cortexbank.banking.domain.AccountType;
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

import java.util.UUID;

@Entity
@Table(name = "accounts", schema = "banking")
public class AccountEntity {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 32)
    private AccountType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AccountStatus status;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "balance_amount", nullable = false, precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "balance_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable balance;

    protected AccountEntity() {
    }

    public AccountEntity(Account account) {
        this.id = account.getId();
        this.customerId = account.getCustomerId();
        this.type = account.getType();
        this.status = account.getStatus();
        this.balance = new MoneyEmbeddable(account.getBalance());
    }

    public Account toDomain() {
        return new Account(id, customerId, type, status, balance.toDomain());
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
        return balance.toDomain();
    }
}
