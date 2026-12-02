package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.LedgerEntry;
import com.cortexbank.banking.domain.repository.LedgerRepository;
import com.cortexbank.banking.persistence.jpa.LedgerEntryEntity;
import com.cortexbank.banking.persistence.jpa.LedgerEntryJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class LedgerRepositoryAdapter implements LedgerRepository {

    private final LedgerEntryJpaRepository jpaRepository;

    public LedgerRepositoryAdapter(LedgerEntryJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<LedgerEntry> saveAll(List<LedgerEntry> entries) {
        List<LedgerEntryEntity> entities = entries.stream()
                .map(LedgerEntryEntity::new)
                .toList();
        return jpaRepository.saveAll(entities).stream()
                .map(LedgerEntryEntity::toDomain)
                .toList();
    }

    @Override
    public List<LedgerEntry> findByAccountId(UUID accountId) {
        return jpaRepository.findAllByAccountId(accountId).stream()
                .map(LedgerEntryEntity::toDomain)
                .toList();
    }

    @Override
    public List<LedgerEntry> findByOperationId(UUID operationId) {
        return jpaRepository.findAllByOperationId(operationId).stream()
                .map(LedgerEntryEntity::toDomain)
                .toList();
    }
}
