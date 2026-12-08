package org.example.repository;

import org.example.entity.CashDeposit;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 */
public interface CashDepositRepository extends JpaRepository<CashDeposit, String> {
}
