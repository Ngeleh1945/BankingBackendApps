package org.example.service;

import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.response.CashWithdrawalAtmResponse;
import org.example.entity.CashWithdrawalAtm;
import org.example.entity.TransactionHistory;

import java.util.Optional;

/**
 * Service interface for managing ATM cash withdrawal metadata.
 * Handles creation, retrieval, and update of ATM-specific withdrawal details
 * linked to a transaction history record.
 */
public interface CashWithdrawalAtmService {

  /**
   * Creates and persists ATM cash withdrawal metadata for an existing transaction.
   *
   * @param request the request containing ATM withdrawal details including transaction ID,
   *                ATM ID, terminal ID, reference number, and dispense status
   * @return the created ATM cash withdrawal metadata response
   * @throws IllegalArgumentException if the transaction does not exist, is not a cash withdrawal,
   *                                  or ATM metadata already exists for the transaction
   */
  CashWithdrawalAtmResponse createAtmWithdrawal(CashWithdrawalAtmRequest request);

  /**
   * Retrieves ATM cash withdrawal metadata by its withdrawal ID.
   *
   * @param withdrawalId the unique withdrawal identifier
   * @return an Optional containing the ATM withdrawal response if found
   */
  Optional<CashWithdrawalAtmResponse> getAtmWithdrawalById(String withdrawalId);

  /**
   * Retrieves ATM cash withdrawal metadata by its associated transaction ID.
   *
   * @param transactionId the transaction ID
   * @return an Optional containing the ATM withdrawal response if found
   */
  Optional<CashWithdrawalAtmResponse> getAtmWithdrawalByTransactionId(String transactionId);

  /**
   * Updates the dispense status of an ATM cash withdrawal.
   *
   * @param withdrawalId the unique withdrawal identifier
   * @param dispenseStatus the new dispense status
   * @return the updated ATM withdrawal response
   * @throws IllegalArgumentException if the withdrawal record does not exist
   *                                  or the status transition is invalid
   */
  CashWithdrawalAtmResponse updateDispenseStatus(String withdrawalId, String dispenseStatus);

  /**
   * Checks if ATM cash withdrawal metadata exists for the given transaction.
   *
   * @param transaction the transaction history record
   * @return true if ATM metadata exists for this transaction
   */
  boolean existsByTransaction(TransactionHistory transaction);
}