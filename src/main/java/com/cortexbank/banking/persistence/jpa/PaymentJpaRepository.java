package com.cortexbank.banking.persistence.jpa;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends Repository<PaymentEntity, UUID> {

    PaymentEntity save(PaymentEntity payment);

    Optional<PaymentEntity> findById(UUID id);

    List<PaymentEntity> findAllByAccountId(UUID accountId);
}
