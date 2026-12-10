
package org.example.service;

import org.example.dto.common.TransactionHistoryCommand;
import org.example.entity.TransactionHistory;
import org.springframework.security.core.Authentication;

/**
 * Defines operations for managing transaction history
 * and cash deposit records.
 */
public interface TransactionHistoryService {

  /**
   * Creates and persists a transaction history record.
   *
   * @param command transaction data to be saved
   * @return the persisted transaction history
   */
  TransactionHistory createHistory(TransactionHistoryCommand command);

  /**
   * Creates and persists additional cash deposit information
   * associated with an existing transaction.
   *
   * @param transaction the transaction history associated with the deposit
   * @param depositorIdentityNumber the identity number of the depositor
   * @param depositorName the name of the depositor
   * @param branchName the branch where the deposit is processed
   * @param authentication the authentication of the currently logged-in user
   * @param description additional information about the deposit
   */
  void createCashDeposit(
      TransactionHistory transaction,
      String depositorIdentityNumber,
      String depositorName,
      String branchName,
      Authentication authentication,
      String description
  );

  /**
   * Generates a unique transaction identifier.
   *
   * @return generated transaction identifier
   */
  String generateTransactionId();
}
