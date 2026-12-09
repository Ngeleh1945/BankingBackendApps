package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.example.entity.TransactionHistory;
import org.example.repository.TransactionHistoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class TransactionHistoryRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private TransactionHistoryRepository transactionHistoryRepository;

  private TransactionHistory createTransaction(String transactionId, String senderAccount, String receiverAccount) {
    TransactionHistory tx = new TransactionHistory();
    tx.setTransactionId(transactionId);
    tx.setSenderAccountNumber(senderAccount);
    tx.setSenderBank("Bank A");
    tx.setReceiverAccountNumber(receiverAccount);
    tx.setReceiverBank("Bank B");
    tx.setAmount(new BigDecimal("100000.00"));
    tx.setTransactionType("TRANSFER");
    tx.setStatus("SUCCESS");
    tx.setCreatedAt(Instant.now());
    return tx;
  }

  @Test
  @DisplayName("Save and find transaction by transactionId")
  void saveAndFindByTransactionId() {
    TransactionHistory tx = createTransaction("TXN001", "ACC001", "ACC002");

    TransactionHistory saved = transactionHistoryRepository.save(tx);

    assertThat(saved).isNotNull();
    assertThat(saved.getTransactionId()).isEqualTo("TXN001");

    TransactionHistory found = transactionHistoryRepository.findById("TXN001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getSenderAccountNumber()).isEqualTo("ACC001");
    assertThat(found.getReceiverAccountNumber()).isEqualTo("ACC002");
    assertThat(found.getAmount()).isEqualByComparingTo("100000.00");
  }

  @Test
  @DisplayName("Find all transactions")
  void findAll() {
    TransactionHistory tx1 = createTransaction("TXN001", "ACC001", "ACC002");
    TransactionHistory tx2 = createTransaction("TXN002", "ACC003", "ACC004");

    transactionHistoryRepository.save(tx1);
    transactionHistoryRepository.save(tx2);

    List<TransactionHistory> all = transactionHistoryRepository.findAll();
    assertThat(all).hasSize(2);
  }

  @Test
  @DisplayName("Update transaction")
  void updateTransaction() {
    TransactionHistory tx = createTransaction("TXN001", "ACC001", "ACC002");
    transactionHistoryRepository.save(tx);

    TransactionHistory found = transactionHistoryRepository.findById("TXN001").orElseThrow();
    found.setStatus("FAILED");
    found.setAmount(new BigDecimal("50000.00"));
    transactionHistoryRepository.save(found);

    TransactionHistory updated = transactionHistoryRepository.findById("TXN001").orElseThrow();
    assertThat(updated.getStatus()).isEqualTo("FAILED");
    assertThat(updated.getAmount()).isEqualByComparingTo("50000.00");
  }

  @Test
  @DisplayName("Delete transaction")
  void deleteTransaction() {
    TransactionHistory tx = createTransaction("TXN001", "ACC001", "ACC002");
    transactionHistoryRepository.save(tx);

    transactionHistoryRepository.deleteById("TXN001");

    assertThat(transactionHistoryRepository.findById("TXN001")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent transactionId returns empty")
  void findByNonExistentTransactionId() {
    assertThat(transactionHistoryRepository.findById("NONEXISTENT")).isEmpty();
  }

  @Test
  @DisplayName("Exists by transactionId")
  void existsByTransactionId() {
    TransactionHistory tx = createTransaction("TXN001", "ACC001", "ACC002");
    transactionHistoryRepository.save(tx);

    assertThat(transactionHistoryRepository.existsById("TXN001")).isTrue();
    assertThat(transactionHistoryRepository.existsById("NONEXISTENT")).isFalse();
  }
}