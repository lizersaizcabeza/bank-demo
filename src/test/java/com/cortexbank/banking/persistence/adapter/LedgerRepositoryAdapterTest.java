package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.LedgerDirection;
import com.cortexbank.banking.domain.LedgerEntry;
import com.cortexbank.banking.domain.LedgerEntryType;
import com.cortexbank.banking.domain.Money;
import com.cortexbank.banking.persistence.jpa.LedgerEntryEntity;
import com.cortexbank.banking.persistence.jpa.LedgerEntryJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LedgerRepositoryAdapterTest {

    @Mock
    private LedgerEntryJpaRepository jpaRepository;

    @InjectMocks
    private LedgerRepositoryAdapter adapter;

    @Test
    void savesLedgerEntriesAndReturnsTheirDomainRepresentations() {
        LedgerEntry entry = new LedgerEntry(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LedgerEntryType.TRANSFER,
                LedgerDirection.DEBIT,
                Money.of("25.00", "USD"),
                Instant.parse("2026-01-01T10:00:00Z"));
        when(jpaRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<LedgerEntry> saved = adapter.saveAll(List.of(entry));

        assertThat(saved).usingRecursiveFieldByFieldElementComparator().containsExactly(entry);
    }
}
