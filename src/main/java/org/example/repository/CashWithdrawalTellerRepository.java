package org.example.repository;

import java.util.Optional;
import org.example.entity.CashWithdrawalTeller;
import org.example.entity.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing teller cash withdrawal records.
 */
public interface CashWithdrawalTellerRepository
    extends JpaRepository<CashWithdrawalTeller, String> {

  /**
   * Finds a teller cash withdrawal record associated with the given transaction history.
   *
   * @param transactionId the {@link TransactionHistory} entity linked to the withdrawal
   * @return an {@link Optional} containing the matching
   *      {@link CashWithdrawalTeller}, or empty if none found
   */
  Optional<CashWithdrawalTeller> findByTransactionId(TransactionHistory transactionId);

  /**
   * Checks whether a teller cash withdrawal record exists for the given transaction history.
   *
   * @param transactionId the {@link TransactionHistory} entity to check
   * @return {@code true} if a record exists, {@code false} otherwise
   */
  boolean existsByTransactionId(TransactionHistory transactionId);
}