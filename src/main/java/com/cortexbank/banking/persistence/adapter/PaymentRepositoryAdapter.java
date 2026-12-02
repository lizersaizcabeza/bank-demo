package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Payment;
import com.cortexbank.banking.domain.repository.PaymentRepository;
import com.cortexbank.banking.persistence.jpa.PaymentEntity;
import com.cortexbank.banking.persistence.jpa.PaymentJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final PaymentJpaRepository jpaRepository;

    public PaymentRepositoryAdapter(PaymentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Payment save(Payment payment) {
        return jpaRepository.save(new PaymentEntity(payment)).toDomain();
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        return jpaRepository.findById(id).map(PaymentEntity::toDomain);
    }

    @Override
    public List<Payment> findByAccountId(UUID accountId) {
        return jpaRepository.findAllByAccountId(accountId).stream()
                .map(PaymentEntity::toDomain)
                .toList();
    }
}
