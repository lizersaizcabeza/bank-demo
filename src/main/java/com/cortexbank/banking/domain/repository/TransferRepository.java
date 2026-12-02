package com.cortexbank.banking.domain.repository;

import com.cortexbank.banking.domain.Transfer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferRepository {

    Transfer save(Transfer transfer);

    Optional<Transfer> findById(UUID id);

    List<Transfer> findBySourceAccountId(UUID accountId);

    List<Transfer> findByTargetAccountId(UUID accountId);
}
