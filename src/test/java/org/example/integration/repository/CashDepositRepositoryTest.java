package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import org.example.entity.CashDeposit;
import org.example.entity.TransactionHistory;
import org.example.repository.CashDepositRepository;
import org.example.repository.TransactionHistoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class CashDepositRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CashDepositRepository cashDepositRepository;

  @Autowired
  private TransactionHistoryRepository transactionHistoryRepository;

  private TransactionHistory createTransactionHistory(String transactionId) {
    TransactionHistory tx = new TransactionHistory();
    tx.setTransactionId(transactionId);
    tx.setSenderAccountNumber("ACC001");
    tx.setSenderBank("Bank A");
    tx.setReceiverAccountNumber("ACC002");
    tx.setReceiverBank("Bank B");
    tx.setAmount(new java.math.BigDecimal("100000.00"));
    tx.setTransactionType("TRANSFER");
    tx.setStatus("SUCCESS");
    tx.setCreatedAt(Instant.now());
    return transactionHistoryRepository.save(tx);
  }

  private CashDeposit createCashDeposit(String depositId, TransactionHistory transaction) {
    CashDeposit deposit = new CashDeposit();
    deposit.setDepositId(depositId);
    deposit.setTransactionId(transaction);
    deposit.setDepositorIdentityNumber("12345678901234567890123456789012345");
    deposit.setDepositorName("John Doe");
    deposit.setDepositSlipNumber("SLIP001");
    deposit.setBranchName("Main Branch");
    deposit.setTellerId("TELLER001");
    deposit.setDescription("Cash deposit");
    deposit.setCreatedAt(Instant.now());
    return deposit;
  }

  @Test
  @DisplayName("Save and find cash deposit by depositId")
  void saveAndFindByDepositId() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);

    CashDeposit saved = cashDepositRepository.save(deposit);

    assertThat(saved).isNotNull();
    assertThat(saved.getDepositId()).isEqualTo("DEP001");
    assertThat(saved.getTransactionId()).isNotNull();
    assertThat(saved.getTransactionId().getTransactionId()).isEqualTo("TXN001");

    CashDeposit found = cashDepositRepository.findById("DEP001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getDepositorName()).isEqualTo("John Doe");
    assertThat(found.getBranchName()).isEqualTo("Main Branch");
  }

  @Test
  @DisplayName("Find all cash deposits")
  void findAll() {
    TransactionHistory tx1 = createTransactionHistory("TXN001");
    TransactionHistory tx2 = createTransactionHistory("TXN002");

    CashDeposit dep1 = createCashDeposit("DEP001", tx1);
    CashDeposit dep2 = createCashDeposit("DEP002", tx2);

    cashDepositRepository.save(dep1);
    cashDepositRepository.save(dep2);

    List<CashDeposit> all = cashDepositRepository.findAll();
    assertThat(all).hasSize(2);
  }

  @Test
  @DisplayName("Update cash deposit")
  void updateCashDeposit() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    cashDepositRepository.save(deposit);

    CashDeposit found = cashDepositRepository.findById("DEP001").orElseThrow();
    found.setDepositorName("Jane Smith");
    found.setBranchName("Updated Branch");
    cashDepositRepository.save(found);

    CashDeposit updated = cashDepositRepository.findById("DEP001").orElseThrow();
    assertThat(updated.getDepositorName()).isEqualTo("Jane Smith");
    assertThat(updated.getBranchName()).isEqualTo("Updated Branch");
  }

  @Test
  @DisplayName("Delete cash deposit")
  void deleteCashDeposit() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    cashDepositRepository.save(deposit);

    cashDepositRepository.deleteById("DEP001");

    assertThat(cashDepositRepository.findById("DEP001")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent depositId returns empty")
  void findByNonExistentDepositId() {
    assertThat(cashDepositRepository.findById("NONEXISTENT")).isEmpty();
  }

  @Test
  @DisplayName("Unique transaction_id constraint violation on saveAndFlush")
  void uniqueTransactionIdConstraint() {
    TransactionHistory tx = createTransactionHistory("TXN001");

    CashDeposit dep1 = createCashDeposit("DEP001", tx);
    CashDeposit dep2 = createCashDeposit("DEP002", tx);

    cashDepositRepository.save(dep1);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(dep2))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Foreign key constraint: transaction_id must exist in transaction_history")
  void transactionIdFkConstraint() {
    CashDeposit deposit = new CashDeposit();
    deposit.setDepositId("DEP001");
    deposit.setTransactionId(new TransactionHistory()); // Not persisted, no ID
    deposit.setDepositorIdentityNumber("12345678901234567890123456789012345");
    deposit.setDepositorName("John Doe");
    deposit.setDepositSlipNumber("SLIP001");
    deposit.setBranchName("Main Branch");
    deposit.setTellerId("TELLER001");
    deposit.setDescription("Cash deposit");
    deposit.setCreatedAt(Instant.now());

    // Set a transactionId that doesn't exist in transaction_history
    TransactionHistory nonExistentTx = new TransactionHistory();
    nonExistentTx.setTransactionId("NONEXISTENT_TXN");
    deposit.setTransactionId(nonExistentTx);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Not null constraint on depositorIdentityNumber")
  void notNullDepositorIdentityNumber() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    deposit.setDepositorIdentityNumber(null);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Not null constraint on depositorName")
  void notNullDepositorName() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    deposit.setDepositorName(null);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Not null constraint on depositSlipNumber")
  void notNullDepositSlipNumber() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    deposit.setDepositSlipNumber(null);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Not null constraint on branchName")
  void notNullBranchName() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    deposit.setBranchName(null);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Not null constraint on tellerId")
  void notNullTellerId() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    deposit.setTellerId(null);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Not null constraint on description")
  void notNullDescription() {
    TransactionHistory tx = createTransactionHistory("TXN001");
    CashDeposit deposit = createCashDeposit("DEP001", tx);
    deposit.setDescription(null);

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Not null constraint on transactionId")
  void notNullTransactionId() {
    CashDeposit deposit = new CashDeposit();
    deposit.setDepositId("DEP001");
    deposit.setTransactionId(null);
    deposit.setDepositorIdentityNumber("12345678901234567890123456789012345");
    deposit.setDepositorName("John Doe");
    deposit.setDepositSlipNumber("SLIP001");
    deposit.setBranchName("Main Branch");
    deposit.setTellerId("TELLER001");
    deposit.setDescription("Cash deposit");
    deposit.setCreatedAt(Instant.now());

    assertThatThrownBy(() -> cashDepositRepository.saveAndFlush(deposit))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}