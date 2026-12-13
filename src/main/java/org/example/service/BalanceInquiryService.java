
package org.example.service;

import java.util.Optional;
import org.example.dto.response.BankAccountResponse;
import org.example.enums.BankingChannel;
import org.springframework.security.core.Authentication;

/**
 * Service interface for handling bank account inquiries across
 * different banking channels.
 *
 * <p>This service provides a centralized entry point for retrieving
 * bank account information while ensuring that the requesting user
 * is properly authenticated and authorized to access the requested
 * banking channel.</p>
 *
 * <p>Supported banking channels include teller, ATM, mobile banking,
 * and internet banking.</p>
 */
public interface BalanceInquiryService {

  /**
   * Retrieves a bank account by its account number after validating
   * the requested banking channel and the requester's authorization.
   *
   * @param accountNumber the account number to be retrieved
   * @param channel the banking channel used to perform the inquiry
   * @param authentication the authentication information of the requester
   * @return an {@link Optional} containing the bank account if found,
   *         or an empty {@link Optional} if the account does not exist
   */
  BankAccountResponse getBankAccount(
      String accountNumber,
      BankingChannel channel,
      Authentication authentication
  );
}