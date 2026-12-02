package com.cortexbank.banking.domain.repository;

import com.cortexbank.banking.domain.LedgerEntry;

import java.util.List;
import java.util.UUID;

public interface LedgerRepository {

    List<LedgerEntry> saveAll(List<LedgerEntry> entries);

    List<LedgerEntry> findByAccountId(UUID accountId);

    List<LedgerEntry> findByOperationId(UUID operationId);
}
