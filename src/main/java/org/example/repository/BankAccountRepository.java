package org.example.repository;

import org.example.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Interface BankAccount for managing account bank data.
 */
public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
}
