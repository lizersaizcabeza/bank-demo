package com.cortexbank.banking.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {

    @Test
    void debitsAndCreditsOnlyPositiveAmountsInTheAccountCurrency() {
        Account account = new Account(
                UUID.randomUUID(),
                UUID.randomUUID(),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("100.00", "USD"));

        account.debit(Money.of("25.00", "USD"));
        account.credit(Money.of("10.00", "USD"));

        assertEquals(Money.of("85.00", "USD"), account.getBalance());
        assertThrows(IllegalArgumentException.class, () -> account.credit(Money.of("1.00", "EUR")));
    }

    @Test
    void preventsOverdraftAndTransactionsOnInactiveAccounts() {
        Account account = new Account(
                UUID.randomUUID(),
                UUID.randomUUID(),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("10.00", "USD"));

        assertThrows(IllegalStateException.class, () -> account.debit(Money.of("11.00", "USD")));
        account.changeStatus(AccountStatus.BLOCKED);
        assertThrows(IllegalStateException.class, () -> account.credit(Money.of("1.00", "USD")));
    }

    @Test
    void cannotCloseAnAccountWithABalance() {
        Account account = new Account(
                UUID.randomUUID(),
                UUID.randomUUID(),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("0.01", "USD"));

        assertThrows(IllegalStateException.class, () -> account.changeStatus(AccountStatus.CLOSED));
    }
}
