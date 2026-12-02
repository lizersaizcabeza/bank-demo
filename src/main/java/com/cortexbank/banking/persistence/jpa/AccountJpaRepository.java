package com.cortexbank.banking.persistence.jpa;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountJpaRepository extends Repository<AccountEntity, UUID> {

    Optional<AccountEntity> findById(UUID id);

    List<AccountEntity> findAllByCustomerId(UUID customerId);

    AccountEntity save(AccountEntity account);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from AccountEntity account where account.id = :id")
    Optional<AccountEntity> findByIdForUpdate(@Param("id") UUID id);
}
