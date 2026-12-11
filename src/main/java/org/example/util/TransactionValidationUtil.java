
package org.example.util;

import java.math.BigDecimal;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.entity.BankAccount;
import org.example.enums.CashWithdrawalMethod;
import org.jspecify.annotations.NonNull;

/**
 * Interface defines validation operations for bank transactions,
 * including transaction amounts, account balances,
 * and cash withdrawal requests.
 */
public interface TransactionValidationUtil {

  /**
   * Validates that the transaction amount is greater than zero.
   *
   * @param amount transaction amount to validate
   * @throws IllegalArgumentException if the amount is zero or negative
   */
  void validateAmount(@NonNull BigDecimal amount);

  /**
   * Validates whether the account balance remains above
   * the required minimum balance after a transaction.
   *
   * @param account bank account to validate
   * @param amount transaction amount to deduct
   * @throws IllegalArgumentException if the remaining balance
   *                                   is below the minimum balance
   */
  void validateMinimumBalance(
      @NonNull BankAccount account,
      @NonNull BigDecimal amount
  );

  /**
   * Validates the cash withdrawal method and ensures that
   * only the corresponding ATM or Teller request is provided.
   *
   * @param method selected cash withdrawal method
   * @param atmRequest ATM withdrawal details
   * @param tellerRequest Teller withdrawal details
   * @throws IllegalArgumentException if the method is missing
   *                                  or the provided request details
   *                                  do not match the selected method
   */
  void validateWithdrawalRequest(
      CashWithdrawalMethod method,
      CashWithdrawalAtmRequest atmRequest,
      CashWithdrawalTellerRequest tellerRequest
  );
}
