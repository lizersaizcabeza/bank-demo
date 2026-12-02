package com.cortexbank.banking.persistence.jpa;

import com.cortexbank.banking.domain.Account;
import com.cortexbank.banking.domain.AccountStatus;
import com.cortexbank.banking.domain.AccountType;
import com.cortexbank.banking.domain.Customer;
import com.cortexbank.banking.domain.LedgerDirection;
import com.cortexbank.banking.domain.LedgerEntry;
import com.cortexbank.banking.domain.LedgerEntryType;
import com.cortexbank.banking.domain.Money;
import com.cortexbank.banking.domain.Payment;
import com.cortexbank.banking.domain.Transfer;
import com.cortexbank.banking.domain.repository.AccountRepository;
import com.cortexbank.banking.domain.repository.CustomerRepository;
import com.cortexbank.banking.domain.repository.LedgerRepository;
import com.cortexbank.banking.domain.repository.PaymentRepository;
import com.cortexbank.banking.domain.repository.TransferRepository;
import com.cortexbank.banking.persistence.adapter.AccountRepositoryAdapter;
import com.cortexbank.banking.persistence.adapter.CustomerRepositoryAdapter;
import com.cortexbank.banking.persistence.adapter.LedgerRepositoryAdapter;
import com.cortexbank.banking.persistence.adapter.PaymentRepositoryAdapter;
import com.cortexbank.banking.persistence.adapter.TransferRepositoryAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({
        CustomerRepositoryAdapter.class,
        AccountRepositoryAdapter.class,
        PaymentRepositoryAdapter.class,
        TransferRepositoryAdapter.class,
        LedgerRepositoryAdapter.class
})
class BankingJpaRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private LedgerRepository ledgerRepository;

    @Test
    void customerAndAccountRepositoriesSupportInternalQueriesAndAccountLocking() {
        Customer customer = new Customer(UUID.randomUUID(), "PASSPORT");
        entityManager.persist(new CustomerEntity(customer));
        Account account = new Account(
                UUID.randomUUID(),
                customer.getId(),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("125.00", "USD"));
        accountRepository.save(account);
        entityManager.flush();
        entityManager.clear();

        assertThat(customerRepository.findById(customer.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(customer);
        assertThat(customerRepository.findByDocumentType("PASSPORT"))
                .extracting(Customer::getDocumentType)
                .containsExactly("PASSPORT");
        assertThat(accountRepository.findByCustomerId(customer.getId()))
                .extracting(Account::getId)
                .containsExactly(account.getId());
        assertThat(accountRepository.findByIdForUpdate(account.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(account);

        Account debited = accountRepository.findById(account.getId()).orElseThrow();
        debited.debit(Money.of("25.00", "USD"));
        accountRepository.save(debited);
        entityManager.flush();
        entityManager.clear();

        assertThat(accountRepository.findById(account.getId()).orElseThrow().getBalance())
                .isEqualTo(Money.of("100.00", "USD"));
    }

    @Test
    void paymentAndTransferRepositoriesPreserveDomainState() {
        UUID customerId = UUID.randomUUID();
        entityManager.persist(new CustomerEntity(new Customer(customerId, "NATIONAL_ID")));
        Account source = new Account(
                UUID.randomUUID(),
                customerId,
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("100.00", "USD"));
        Account target = new Account(
                UUID.randomUUID(),
                customerId,
                AccountType.SAVINGS,
                AccountStatus.ACTIVE,
                Money.of("0.00", "USD"));
        accountRepository.save(source);
        accountRepository.save(target);

        Instant now = Instant.parse("2026-01-01T10:00:00Z");
        Payment authorizedPayment = Payment.authorize(
                UUID.randomUUID(), source.getId(), Money.of("20.00", "USD"), "merchant-1", now);
        Payment capturedPayment = Payment.authorize(
                UUID.randomUUID(), source.getId(), Money.of("40.00", "USD"), "merchant-2", now);
        capturedPayment.capture(Money.of("35.00", "USD"), now.plusSeconds(5));
        Payment rejectedPayment = Payment.reject(
                UUID.randomUUID(),
                source.getId(),
                Money.of("15.00", "USD"),
                "merchant-3",
                "insufficient funds",
                now);
        Transfer requestedTransfer = Transfer.request(
                UUID.randomUUID(), source.getId(), target.getId(), Money.of("30.00", "USD"), now);
        Transfer completedTransfer = Transfer.request(
                UUID.randomUUID(), target.getId(), source.getId(), Money.of("10.00", "USD"), now);
        completedTransfer.complete(now.plusSeconds(2));
        Transfer rejectedTransfer = Transfer.request(
                UUID.randomUUID(), source.getId(), target.getId(), Money.of("200.00", "USD"), now);
        rejectedTransfer.reject("insufficient funds");

        paymentRepository.save(authorizedPayment);
        paymentRepository.save(capturedPayment);
        paymentRepository.save(rejectedPayment);
        transferRepository.save(requestedTransfer);
        transferRepository.save(completedTransfer);
        transferRepository.save(rejectedTransfer);
        entityManager.flush();
        entityManager.clear();

        assertThat(paymentRepository.findById(authorizedPayment.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(authorizedPayment);
        assertThat(paymentRepository.findById(capturedPayment.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(capturedPayment);
        assertThat(paymentRepository.findById(rejectedPayment.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(rejectedPayment);
        assertThat(paymentRepository.findByAccountId(source.getId()))
                .extracting(Payment::getId)
                .containsExactlyInAnyOrder(
                        authorizedPayment.getId(), capturedPayment.getId(), rejectedPayment.getId());
        assertThat(transferRepository.findById(requestedTransfer.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(requestedTransfer);
        assertThat(transferRepository.findById(completedTransfer.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(completedTransfer);
        assertThat(transferRepository.findById(rejectedTransfer.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(rejectedTransfer);
        assertThat(transferRepository.findBySourceAccountId(source.getId()))
                .extracting(Transfer::getId)
                .containsExactlyInAnyOrder(requestedTransfer.getId(), rejectedTransfer.getId());
        assertThat(transferRepository.findByTargetAccountId(target.getId()))
                .extracting(Transfer::getId)
                .containsExactlyInAnyOrder(requestedTransfer.getId(), rejectedTransfer.getId());
    }

    @Test
    void rejectedOperationsCanBeRecordedForUnknownAccountIds() {
        Instant now = Instant.parse("2026-01-01T10:00:00Z");
        UUID missingSourceId = UUID.randomUUID();
        UUID missingTargetId = UUID.randomUUID();
        Payment rejectedPayment = Payment.reject(
                UUID.randomUUID(),
                missingSourceId,
                Money.of("12.00", "USD"),
                "merchant-unknown",
                "account not found",
                now);
        Transfer rejectedTransfer = Transfer.request(
                UUID.randomUUID(),
                missingSourceId,
                missingTargetId,
                Money.of("20.00", "USD"),
                now);
        rejectedTransfer.reject("account not found");

        paymentRepository.save(rejectedPayment);
        transferRepository.save(rejectedTransfer);
        entityManager.flush();
        entityManager.clear();

        assertThat(paymentRepository.findById(rejectedPayment.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(rejectedPayment);
        assertThat(transferRepository.findById(rejectedTransfer.getId()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(rejectedTransfer);
    }

    @Test
    void ledgerRepositoryStoresImmutableEntriesAndSupportsOperationQueries() {
        UUID customerId = UUID.randomUUID();
        entityManager.persist(new CustomerEntity(new Customer(customerId, "NATIONAL_ID")));
        Account account = new Account(
                UUID.randomUUID(),
                customerId,
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                Money.of("75.00", "USD"));
        accountRepository.save(account);

        LedgerEntry entry = new LedgerEntry(
                UUID.randomUUID(),
                account.getId(),
                UUID.randomUUID(),
                LedgerEntryType.TRANSFER,
                LedgerDirection.DEBIT,
                Money.of("25.00", "USD"),
                Instant.parse("2026-01-01T10:00:00Z"));
        ledgerRepository.saveAll(List.of(entry));
        entityManager.flush();
        entityManager.clear();

        assertThat(ledgerRepository.findByAccountId(account.getId())).containsExactly(entry);
        assertThat(ledgerRepository.findByOperationId(entry.operationId())).containsExactly(entry);
    }
}
