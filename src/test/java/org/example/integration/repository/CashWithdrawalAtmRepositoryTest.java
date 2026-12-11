
package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;

import org.example.entity.CashWithdrawalAtm;
import org.example.entity.TransactionHistory;
import org.example.repository.CashWithdrawalAtmRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class CashWithdrawalAtmRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CashWithdrawalAtmRepository repository;

  @Autowired
  private TestEntityManager entityManager;

  @Test
  void saveAndFindById_success() {
    TransactionHistory transaction = persistTransaction();

    CashWithdrawalAtm withdrawal = createAtmWithdrawal(transaction);

    CashWithdrawalAtm saved = repository.saveAndFlush(withdrawal);

    assertThat(saved.getWithdrawalId()).isEqualTo(withdrawal.getWithdrawalId());

    assertThat(repository.findById(saved.getWithdrawalId()))
        .isPresent()
        .get()
        .satisfies(found -> {
          assertThat(found.getAtmId()).isEqualTo("ATM-001");
          assertThat(found.getTerminalId()).isEqualTo("TERM-001");
          assertThat(found.getReferenceNumber()).isEqualTo("REF-001");
          assertThat(found.getDispenseStatus()).isEqualTo("SUCCESS");
          assertThat(found.getTransactionId().getTransactionId())
              .isEqualTo(transaction.getTransactionId());
        });
  }

  @Test
  void findByTransactionId_whenRecordExists_returnsWithdrawal() {
    TransactionHistory transaction = persistTransaction();

    CashWithdrawalAtm withdrawal = createAtmWithdrawal(transaction);
    repository.saveAndFlush(withdrawal);

    assertThat(repository.findByTransactionId(transaction))
        .isPresent()
        .get()
        .extracting(CashWithdrawalAtm::getWithdrawalId)
        .isEqualTo(withdrawal.getWithdrawalId());
  }

  @Test
  void findByTransactionId_whenRecordDoesNotExist_returnsEmpty() {
    TransactionHistory transaction = persistTransaction();

    assertThat(repository.findByTransactionId(transaction)).isEmpty();
  }

  @Test
  void existsByTransactionId_whenRecordExists_returnsTrue() {
    TransactionHistory transaction = persistTransaction();

    repository.saveAndFlush(createAtmWithdrawal(transaction));

    assertThat(repository.existsByTransactionId(transaction)).isTrue();
  }

  @Test
  void existsByTransactionId_whenRecordDoesNotExist_returnsFalse() {
    TransactionHistory transaction = persistTransaction();

    assertThat(repository.existsByTransactionId(transaction)).isFalse();
  }

  @Test
  void save_whenTransactionIdAlreadyExists_throwsDataIntegrityViolationException() {
    TransactionHistory transaction = persistTransaction();

    repository.saveAndFlush(createAtmWithdrawal(transaction));

    CashWithdrawalAtm duplicate = createAtmWithdrawal(transaction);

    assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void deleteById_whenRecordExists_removesWithdrawal() {
    TransactionHistory transaction = persistTransaction();

    CashWithdrawalAtm saved =
        repository.saveAndFlush(createAtmWithdrawal(transaction));

    repository.deleteById(saved.getWithdrawalId());
    repository.flush();

    assertThat(repository.findById(saved.getWithdrawalId())).isEmpty();
  }

  private TransactionHistory persistTransaction() {
    TransactionHistory transaction = new TransactionHistory();

    transaction.setTransactionId(UUID.randomUUID().toString());
    transaction.setSenderAccountNumber("1234567890");
    transaction.setSenderBank("TEST BANK");
    transaction.setReceiverAccountNumber("CASH");
    transaction.setReceiverBank("-");
    transaction.setAmount(new BigDecimal("500000"));
    transaction.setTransactionType("CASH_WITHDRAWAL");
    transaction.setStatus("SUCCESS");

    return entityManager.persistAndFlush(transaction);
  }

  private CashWithdrawalAtm createAtmWithdrawal(TransactionHistory transaction) {
    CashWithdrawalAtm withdrawal = new CashWithdrawalAtm();

    withdrawal.setWithdrawalId(UUID.randomUUID().toString());
    withdrawal.setTransactionId(transaction);
    withdrawal.setAtmId("ATM-001");
    withdrawal.setTerminalId("TERM-001");
    withdrawal.setReferenceNumber("REF-001");
    withdrawal.setDispenseStatus("SUCCESS");

    return withdrawal;
  }
}
