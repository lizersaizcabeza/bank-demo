package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Money;
import com.cortexbank.banking.domain.Transfer;
import com.cortexbank.banking.persistence.jpa.TransferEntity;
import com.cortexbank.banking.persistence.jpa.TransferJpaRepository;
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
class TransferRepositoryAdapterTest {

    @Mock
    private TransferJpaRepository jpaRepository;

    @InjectMocks
    private TransferRepositoryAdapter adapter;

    @Test
    void savesTransferAndReturnsItsDomainRepresentation() {
        Transfer transfer = Transfer.request(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                Money.of("55.00", "EUR"),
                Instant.parse("2026-01-01T10:00:00Z"));
        when(jpaRepository.save(any(TransferEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Transfer saved = adapter.save(transfer);

        assertThat(saved).usingRecursiveComparison().isEqualTo(transfer);
    }
}
