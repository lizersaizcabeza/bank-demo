package com.cortexbank.banking.persistence.jpa;

import com.cortexbank.banking.domain.Customer;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "customers", schema = "banking")
public class CustomerEntity {

    @Id
    private UUID id;

    @Column(name = "document_type", nullable = false, length = 32)
    private String documentType;

    protected CustomerEntity() {
    }

    public CustomerEntity(Customer customer) {
        this.id = customer.getId();
        this.documentType = customer.getDocumentType();
    }

    public Customer toDomain() {
        return new Customer(id, documentType);
    }

    public UUID getId() {
        return id;
    }

    public String getDocumentType() {
        return documentType;
    }
}
