package com.cortexbank.banking.persistence.jpa;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository extends Repository<CustomerEntity, UUID> {

    Optional<CustomerEntity> findById(UUID id);

    List<CustomerEntity> findAllByDocumentType(String documentType);
}
