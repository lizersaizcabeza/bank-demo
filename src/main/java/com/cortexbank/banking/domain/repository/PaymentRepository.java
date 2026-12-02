package com.cortexbank.banking.domain.repository;

import com.cortexbank.banking.domain.Payment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findById(UUID id);

    List<Payment> findByAccountId(UUID accountId);
}
