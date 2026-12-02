package com.cortexbank.banking.persistence.adapter;

import com.cortexbank.banking.domain.Account;
import com.cortexbank.banking.domain.repository.AccountRepository;
import com.cortexbank.banking.persistence.jpa.AccountEntity;
import com.cortexbank.banking.persistence.jpa.AccountJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpaRepository;

    public AccountRepositoryAdapter(AccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return jpaRepository.findById(id).map(AccountEntity::toDomain);
    }

    @Override
    public List<Account> findByCustomerId(UUID customerId) {
        return jpaRepository.findAllByCustomerId(customerId).stream()
                .map(AccountEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Account> findByIdForUpdate(UUID id) {
        return jpaRepository.findByIdForUpdate(id).map(AccountEntity::toDomain);
    }

    @Override
    public Account save(Account account) {
        return jpaRepository.save(new AccountEntity(account)).toDomain();
    }
}
