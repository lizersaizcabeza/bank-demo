package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Transfer;
import com.cortexbank.banking.domain.repository.TransferRepository;
import com.cortexbank.banking.persistence.jpa.TransferEntity;
import com.cortexbank.banking.persistence.jpa.TransferJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TransferRepositoryAdapter implements TransferRepository {

    private final TransferJpaRepository jpaRepository;

    public TransferRepositoryAdapter(TransferJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transfer save(Transfer transfer) {
        return jpaRepository.save(new TransferEntity(transfer)).toDomain();
    }

    @Override
    public Optional<Transfer> findById(UUID id) {
        return jpaRepository.findById(id).map(TransferEntity::toDomain);
    }

    @Override
    public List<Transfer> findBySourceAccountId(UUID accountId) {
        return jpaRepository.findAllBySourceAccountId(accountId).stream()
                .map(TransferEntity::toDomain)
                .toList();
    }

    @Override
    public List<Transfer> findByTargetAccountId(UUID accountId) {
        return jpaRepository.findAllByTargetAccountId(accountId).stream()
                .map(TransferEntity::toDomain)
                .toList();
    }
}
