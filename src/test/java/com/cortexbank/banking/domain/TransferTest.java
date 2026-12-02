package com.cortexbank.banking.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferTest {

    @Test
    void recordsOneTerminalOutcomeForARequestedTransfer() {
        Transfer transfer = Transfer.request(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                Money.of("20.00", "USD"),
                Instant.parse("2026-01-01T10:00:00Z"));

        transfer.complete(Instant.parse("2026-01-01T10:00:01Z"));

        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> transfer.reject("late rejection"));
    }

    @Test
    void rejectsTransfersBetweenTheSameAccount() {
        UUID accountId = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> Transfer.request(
                        UUID.randomUUID(),
                        accountId,
                        accountId,
                        Money.of("20.00", "USD"),
                        Instant.parse("2026-01-01T10:00:00Z")));
    }
}
