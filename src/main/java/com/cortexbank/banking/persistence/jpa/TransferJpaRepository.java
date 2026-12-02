package com.cortexbank.banking.persistence.jpa;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferJpaRepository extends Repository<TransferEntity, UUID> {

    TransferEntity save(TransferEntity transfer);

    Optional<TransferEntity> findById(UUID id);

    List<TransferEntity> findAllBySourceAccountId(UUID accountId);

    List<TransferEntity> findAllByTargetAccountId(UUID accountId);
}
