package com.cortexbank.banking.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    @Test
    void normalizesAmountToCurrencyPrecision() {
        Money money = new Money(new BigDecimal("10.0"), Currency.getInstance("USD"));

        assertEquals(new BigDecimal("10.00"), money.amount());
    }

    @Test
    void rejectsAmountsWithExcessFractionalDigits() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Money(new BigDecimal("1.001"), Currency.getInstance("USD")));
    }

    @Test
    void rejectsOperationsAcrossDifferentCurrencies() {
        Money usd = Money.of("1.00", "USD");
        Money eur = Money.of("1.00", "EUR");

        assertThrows(IllegalArgumentException.class, () -> usd.add(eur));
    }
}
