package org.example.repository;

import org.example.entity.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Interface of Repository for transaction history.
 */
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, String> {
}
