package com.cortexbank.banking.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerTest {

    @Test
    void comparesCustomersByIdentity() {
        UUID customerId = UUID.randomUUID();

        Customer first = new Customer(customerId, "NATIONAL_ID");
        Customer second = new Customer(customerId, "PASSPORT");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
