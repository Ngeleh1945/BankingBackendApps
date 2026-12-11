package org.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing teller cash withdrawal records.
 */
public interface CashWithdrawalTeller extends JpaRepository<CashWithdrawalTeller, String> {
}