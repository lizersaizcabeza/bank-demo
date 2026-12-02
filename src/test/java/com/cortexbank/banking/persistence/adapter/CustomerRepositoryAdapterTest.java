package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Customer;
import com.cortexbank.banking.persistence.jpa.CustomerEntity;
import com.cortexbank.banking.persistence.jpa.CustomerJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerRepositoryAdapterTest {

    @Mock
    private CustomerJpaRepository jpaRepository;

    @InjectMocks
    private CustomerRepositoryAdapter adapter;

    @Test
    void mapsCustomerQueriesToDomainObjects() {
        Customer expected = new Customer(UUID.randomUUID(), "PASSPORT");
        when(jpaRepository.findById(expected.getId())).thenReturn(Optional.of(new CustomerEntity(expected)));

        assertThat(adapter.findById(expected.getId())).contains(expected);
        verify(jpaRepository).findById(expected.getId());
    }
}
