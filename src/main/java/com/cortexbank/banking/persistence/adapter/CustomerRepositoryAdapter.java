package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Customer;
import com.cortexbank.banking.domain.repository.CustomerRepository;
import com.cortexbank.banking.persistence.jpa.CustomerEntity;
import com.cortexbank.banking.persistence.jpa.CustomerJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;

    public CustomerRepositoryAdapter(CustomerJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return jpaRepository.findById(id).map(CustomerEntity::toDomain);
    }

    @Override
    public List<Customer> findByDocumentType(String documentType) {
        return jpaRepository.findAllByDocumentType(documentType).stream()
                .map(CustomerEntity::toDomain)
                .toList();
    }
}
