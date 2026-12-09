package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.example.entity.BankAccount;
import org.example.repository.BankAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import(TestcontainersConfiguration.class)
class BankAccountRepositoryTest {

  @Autowired
  private BankAccountRepository bankAccountRepository;

  @Test
  @DisplayName("Save and find bank account by account number")
  void saveAndFindById() {
    BankAccount account = new BankAccount();
    account.setAccountNumber("ACC001");
    account.setBalance(new BigDecimal("100000.00"));
    account.setAccountType("SAVINGS");
    account.setNik("NIK001");

    BankAccount saved = bankAccountRepository.save(account);

    assertThat(saved).isNotNull();
    assertThat(saved.getAccountNumber()).isEqualTo("ACC001");

    BankAccount found = bankAccountRepository.findById("ACC001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getBalance()).isEqualByComparingTo("100000.00");
    assertThat(found.getAccountType()).isEqualTo("SAVINGS");
    assertThat(found.getNik()).isEqualTo("NIK001");
  }

  @Test
  @DisplayName("Find all bank accounts")
  void findAll() {
    BankAccount account1 = new BankAccount();
    account1.setAccountNumber("ACC001");
    account1.setBalance(new BigDecimal("100000.00"));
    account1.setAccountType("SAVINGS");
    account1.setNik("NIK001");

    BankAccount account2 = new BankAccount();
    account2.setAccountNumber("ACC002");
    account2.setBalance(new BigDecimal("200000.00"));
    account2.setAccountType("CHECKING");
    account2.setNik("NIK002");

    bankAccountRepository.save(account1);
    bankAccountRepository.save(account2);

    Iterable<BankAccount> all = bankAccountRepository.findAll();
    assertThat(all).hasSize(2);
  }

  @Test
  @DisplayName("Update bank account balance")
  void updateBalance() {
    BankAccount account = new BankAccount();
    account.setAccountNumber("ACC001");
    account.setBalance(new BigDecimal("100000.00"));
    account.setAccountType("SAVINGS");
    account.setNik("NIK001");
    bankAccountRepository.save(account);

    BankAccount found = bankAccountRepository.findById("ACC001").orElseThrow();
    found.setBalance(new BigDecimal("150000.00"));
    bankAccountRepository.save(found);

    BankAccount updated = bankAccountRepository.findById("ACC001").orElseThrow();
    assertThat(updated.getBalance()).isEqualByComparingTo("150000.00");
  }

  @Test
  @DisplayName("Delete bank account")
  void delete() {
    BankAccount account = new BankAccount();
    account.setAccountNumber("ACC001");
    account.setBalance(new BigDecimal("100000.00"));
    account.setAccountType("SAVINGS");
    account.setNik("NIK001");
    bankAccountRepository.save(account);

    bankAccountRepository.deleteById("ACC001");

    assertThat(bankAccountRepository.findById("ACC001")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent ID returns empty")
  void findByNonExistentId() {
    assertThat(bankAccountRepository.findById("NONEXISTENT")).isEmpty();
  }

  @Test
  @DisplayName("Save account with null balance throws constraint violation")
  void saveWithNullBalanceThrowsException() {
    BankAccount account = new BankAccount();
    account.setAccountNumber("ACC002");
    account.setBalance(null);
    account.setAccountType("SAVINGS");
    account.setNik("NIK002");

    assertThatThrownBy(() -> bankAccountRepository.saveAndFlush(account))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}