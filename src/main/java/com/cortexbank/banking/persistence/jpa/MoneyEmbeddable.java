package com.cortexbank.banking.persistence.jpa;

import com.cortexbank.banking.domain.Money;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.util.Currency;

@Embeddable
public class MoneyEmbeddable {

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    protected MoneyEmbeddable() {
    }

    public MoneyEmbeddable(Money money) {
        this.amount = money.amount();
        this.currency = money.currency().getCurrencyCode();
    }

    public Money toDomain() {
        return new Money(amount, Currency.getInstance(currency.trim()));
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}
