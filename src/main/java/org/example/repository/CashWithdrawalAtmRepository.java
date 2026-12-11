package org.example.repository;

import java.util.Optional;
import org.example.entity.CashWithdrawalAtm;
import org.example.entity.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing ATM cash withdrawal records.
 */
public interface CashWithdrawalAtmRepository extends JpaRepository<CashWithdrawalAtm, String> {

  /**
   * Finds an ATM cash withdrawal record associated with the given transaction history.
   *
   * @param transactionId the {@link TransactionHistory} entity linked to the withdrawal
   * @return an {@link Optional} containing the matching
   *      {@link CashWithdrawalAtm}, or empty if none found
   */
  Optional<CashWithdrawalAtm> findByTransactionId(TransactionHistory transactionId);

  /**
   * Checks whether an ATM cash withdrawal record exists for the given transaction history.
   *
   * @param transactionId the {@link TransactionHistory} entity to check
   * @return {@code true} if a record exists, {@code false} otherwise
   */
  boolean existsByTransactionId(TransactionHistory transactionId);
}