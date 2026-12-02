package com.cortexbank.banking.domain;

import java.util.Objects;
import java.util.UUID;

public final class Customer {

    private final UUID id;
    private final String documentType;

    public Customer(UUID id, String documentType) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        if (documentType == null || documentType.isBlank()) {
            throw new IllegalArgumentException("documentType must not be blank");
        }
        this.documentType = documentType.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getDocumentType() {
        return documentType;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Customer customer && id.equals(customer.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
