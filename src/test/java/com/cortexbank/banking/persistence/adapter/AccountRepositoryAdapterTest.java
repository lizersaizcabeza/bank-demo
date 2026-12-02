package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Account;
import com.cortexbank.banking.domain.AccountStatus;
import com.cortexbank.banking.domain.AccountType;
import com.cortexbank.banking.domain.Money;
import com.cortexbank.banking.persistence.jpa.AccountEntity;
import com.cortexbank.banking.persistence.jpa.AccountJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountRepositoryAdapterTest {

    @Mock
    private AccountJpaRepository jpaRepository;

    @InjectMocks
    private AccountRepositoryAdapter adapter;

    @Test
    void locksAccountForUpdateAndMapsItToDomain() {
        Account expected = new Account(
                UUID.randomUUID(),
                UUID.randomUUID(),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("125.00", "USD"));
        when(jpaRepository.findByIdForUpdate(expected.getId())).thenReturn(Optional.of(new AccountEntity(expected)));

        assertThat(adapter.findByIdForUpdate(expected.getId())).contains(expected);
        verify(jpaRepository).findByIdForUpdate(expected.getId());
    }

    @Test
    void savesAccountBalanceChanges() {
        Account account = new Account(
                UUID.randomUUID(),
                UUID.randomUUID(),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("75.00", "USD"));
        when(jpaRepository.save(any(AccountEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(adapter.save(account)).usingRecursiveComparison().isEqualTo(account);
    }
}
