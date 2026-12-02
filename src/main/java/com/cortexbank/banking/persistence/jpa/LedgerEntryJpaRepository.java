package com.cortexbank.banking.persistence.jpa;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.UUID;

public interface LedgerEntryJpaRepository extends Repository<LedgerEntryEntity, UUID> {

    List<LedgerEntryEntity> saveAll(Iterable<LedgerEntryEntity> entries);

    List<LedgerEntryEntity> findAllByAccountId(UUID accountId);

    List<LedgerEntryEntity> findAllByOperationId(UUID operationId);
}
