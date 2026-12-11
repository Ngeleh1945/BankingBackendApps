package org.example.service;

import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.dto.response.CashWithdrawalTellerResponse;
import org.example.entity.CashWithdrawalTeller;
import org.example.entity.TransactionHistory;
import org.springframework.security.core.Authentication;

import java.util.Optional;

/**
 * Service interface for managing Teller cash withdrawal metadata.
 * Handles creation and retrieval of teller-specific withdrawal details
 * linked to a transaction history record.
 */
public interface CashWithdrawalTellerService {

  /**
   * Creates and persists Teller cash withdrawal metadata for an existing transaction.
   * Derives teller identity from the authenticated context.
   *
   * @param request the request containing teller withdrawal details including transaction ID,
   *                withdrawer identity, name, slip number, and branch
   * @param authentication the authentication of the currently logged-in teller
   * @return the created Teller cash withdrawal metadata response
   * @throws IllegalArgumentException if the transaction does not exist, is not a cash withdrawal,
   *                                  or teller metadata already exists for the transaction
   * @throws IllegalStateException if the user is not authenticated
   */
  CashWithdrawalTellerResponse createTellerWithdrawal(
      CashWithdrawalTellerRequest request, Authentication authentication);

  /**
   * Retrieves Teller cash withdrawal metadata by its withdrawal ID.
   *
   * @param withdrawalId the unique withdrawal identifier
   * @return an Optional containing the Teller withdrawal response if found
   */
  Optional<CashWithdrawalTellerResponse> getTellerWithdrawalById(String withdrawalId);

  /**
   * Retrieves Teller cash withdrawal metadata by its associated transaction ID.
   *
   * @param transactionId the transaction ID
   * @return an Optional containing the Teller withdrawal response if found
   */
  Optional<CashWithdrawalTellerResponse> getTellerWithdrawalByTransactionId(String transactionId);

  /**
   * Checks if Teller cash withdrawal metadata exists for the given transaction.
   *
   * @param transaction the transaction history record
   * @return true if Teller metadata exists for this transaction
   */
  boolean existsByTransaction(TransactionHistory transaction);
}