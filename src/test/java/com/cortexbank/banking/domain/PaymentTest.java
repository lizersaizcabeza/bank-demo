package com.cortexbank.banking.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentTest {

    @Test
    void capturesAnAuthorizedPaymentOnlyOnce() {
        Payment payment = Payment.authorize(
                UUID.randomUUID(),
                UUID.randomUUID(),
                Money.of("30.00", "USD"),
                "merchant-1",
                Instant.parse("2026-01-01T10:00:00Z"));

        payment.capture(Money.of("25.00", "USD"), Instant.parse("2026-01-01T10:01:00Z"));

        assertEquals(PaymentStatus.CAPTURED, payment.getStatus());
        assertEquals(Money.of("25.00", "USD"), payment.getCapturedAmount());
        assertThrows(
                IllegalStateException.class,
                () -> payment.capture(Money.of("1.00", "USD"), Instant.parse("2026-01-01T10:02:00Z")));
    }

    @Test
    void rejectsCaptureOverTheAuthorizedAmount() {
        Payment payment = Payment.authorize(
                UUID.randomUUID(),
                UUID.randomUUID(),
                Money.of("30.00", "USD"),
                "merchant-1",
                Instant.parse("2026-01-01T10:00:00Z"));

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.capture(Money.of("31.00", "USD"), Instant.parse("2026-01-01T10:01:00Z")));
    }
}
