package com.cortexbank.banking.domain.repository;

import com.cortexbank.banking.domain.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    Optional<Account> findById(UUID id);

    List<Account> findByCustomerId(UUID customerId);

    Optional<Account> findByIdForUpdate(UUID id);

    Account save(Account account);
}
