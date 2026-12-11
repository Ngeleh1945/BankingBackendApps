
package org.example.util.implementation;

import java.math.BigDecimal;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.entity.BankAccount;
import org.example.enums.CashWithdrawalMethod;
import org.example.enums.TransactionMessage;
import org.example.util.TransactionValidationUtil;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

/**
 * Implements validation operations for bank transactions,
 * including transaction amounts, account balances,
 * and cash withdrawal requests.
 */
@Component
public class TransactionValidationUtilImpl implements TransactionValidationUtil {

  private static final BigDecimal MINIMUM_BALANCE =
      new BigDecimal("100000");

  @Override
  public void validateAmount(@NonNull BigDecimal amount) {
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException(
          TransactionMessage.MINIMUM_TRANSACTION_AMOUNT.getDesc()
      );
    }
  }

  @Override
  public void validateMinimumBalance(
      @NonNull BankAccount account,
      @NonNull BigDecimal amount
  ) {
    BigDecimal remainingBalance = account.getBalance().subtract(amount);

    if (remainingBalance.compareTo(MINIMUM_BALANCE) < 0) {
      throw new IllegalArgumentException(
          TransactionMessage.INSUFFICIENT_BALANCE.getDesc()
      );
    }
  }

  @Override
  public void validateWithdrawalRequest(
      CashWithdrawalMethod method,
      CashWithdrawalAtmRequest atmRequest,
      CashWithdrawalTellerRequest tellerRequest
  ) {
    if (method == null) {
      throw new IllegalArgumentException(
          "Cash withdrawal method must be specified."
      );
    }

    switch (method) {
      case CashWithdrawalMethod selectedMethod
          when selectedMethod == CashWithdrawalMethod.ATM
          && (atmRequest == null || tellerRequest != null) ->

          throw new IllegalArgumentException(
              "ATM withdrawal requires ATM details only."
          );

      case CashWithdrawalMethod selectedMethod
          when selectedMethod == CashWithdrawalMethod.TELLER
          && (tellerRequest == null || atmRequest != null) ->

          throw new IllegalArgumentException(
              "Teller withdrawal requires Teller details only."
          );

      default -> {
        // Request is valid.
      }
    }
  }
}
