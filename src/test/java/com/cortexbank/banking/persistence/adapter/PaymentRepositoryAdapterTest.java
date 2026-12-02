package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Money;
import com.cortexbank.banking.domain.Payment;
import com.cortexbank.banking.persistence.jpa.PaymentEntity;
import com.cortexbank.banking.persistence.jpa.PaymentJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentRepositoryAdapterTest {

    @Mock
    private PaymentJpaRepository jpaRepository;

    @InjectMocks
    private PaymentRepositoryAdapter adapter;

    @Test
    void savesPaymentAndReturnsItsDomainRepresentation() {
        Payment payment = Payment.authorize(
                UUID.randomUUID(),
                UUID.randomUUID(),
                Money.of("40.00", "USD"),
                "merchant-1",
                Instant.parse("2026-01-01T10:00:00Z"));
        when(jpaRepository.save(any(PaymentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment saved = adapter.save(payment);

        assertThat(saved).usingRecursiveComparison().isEqualTo(payment);
    }
}
