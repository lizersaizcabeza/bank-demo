package com.cortexbank.banking.domain.repository;

import com.cortexbank.banking.domain.Customer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {

    Optional<Customer> findById(UUID id);

    List<Customer> findByDocumentType(String documentType);
}
