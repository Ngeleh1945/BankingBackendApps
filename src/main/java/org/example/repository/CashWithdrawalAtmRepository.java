package org.example.repository;

import org.example.entity.CashWithdrawalAtm;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing ATM cash withdrawal records.
 */
public interface CashWithdrawalAtmRepository extends JpaRepository<CashWithdrawalAtm, String> {

  Optional<CashWithdrawalAtm> findByTransactionId(TransactionHistory transactionId);

  boolean existsByTransactionId(TransactionHistory transactionId);
}