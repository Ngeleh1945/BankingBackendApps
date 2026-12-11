
package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;

import org.example.entity.CashWithdrawalTeller;
import org.example.entity.TransactionHistory;
import org.example.repository.CashWithdrawalTellerRepository;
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
class CashWithdrawalTellerRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CashWithdrawalTellerRepository repository;

  @Autowired
  private TestEntityManager entityManager;

  @Test
  void saveAndFindById_success() {
    TransactionHistory transaction = persistTransaction();

    CashWithdrawalTeller withdrawal = createTellerWithdrawal(transaction);

    CashWithdrawalTeller saved = repository.saveAndFlush(withdrawal);

    assertThat(saved.getWithdrawalId()).isEqualTo(withdrawal.getWithdrawalId());

    assertThat(repository.findById(saved.getWithdrawalId()))
        .isPresent()
        .get()
        .satisfies(found -> {
          assertThat(found.getWithdrawerIdentityNumber())
              .isEqualTo("317xxxxxxxxxxxxx");
          assertThat(found.getWithdrawerName()).isEqualTo("Test Withdrawer");
          assertThat(found.getWithdrawalSlipNumber()).isEqualTo("SLIP-001");
          assertThat(found.getBranchName()).isEqualTo("Semarang Branch");
          assertThat(found.getTellerId()).isEqualTo("TELLER-001");
          assertThat(found.getTransactionId().getTransactionId())
              .isEqualTo(transaction.getTransactionId());
        });
  }

  @Test
  void findByTransactionId_whenRecordExists_returnsWithdrawal() {
    TransactionHistory transaction = persistTransaction();

    CashWithdrawalTeller withdrawal = createTellerWithdrawal(transaction);
    repository.saveAndFlush(withdrawal);

    assertThat(repository.findByTransactionId(transaction))
        .isPresent()
        .get()
        .extracting(CashWithdrawalTeller::getWithdrawalId)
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

    repository.saveAndFlush(createTellerWithdrawal(transaction));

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

    repository.saveAndFlush(createTellerWithdrawal(transaction));

    CashWithdrawalTeller duplicate = createTellerWithdrawal(transaction);

    assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void deleteById_whenRecordExists_removesWithdrawal() {
    TransactionHistory transaction = persistTransaction();

    CashWithdrawalTeller saved =
        repository.saveAndFlush(createTellerWithdrawal(transaction));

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

  private CashWithdrawalTeller createTellerWithdrawal(TransactionHistory transaction) {
    CashWithdrawalTeller withdrawal = new CashWithdrawalTeller();

    withdrawal.setWithdrawalId(UUID.randomUUID().toString());
    withdrawal.setTransactionId(transaction);
    withdrawal.setWithdrawerIdentityNumber("317xxxxxxxxxxxxx");
    withdrawal.setWithdrawerName("Test Withdrawer");
    withdrawal.setWithdrawalSlipNumber("SLIP-001");
    withdrawal.setBranchName("Semarang Branch");
    withdrawal.setTellerId("TELLER-001");

    return withdrawal;
  }
}
