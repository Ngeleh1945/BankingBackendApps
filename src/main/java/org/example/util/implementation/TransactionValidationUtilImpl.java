package org.example.util;

import java.math.BigDecimal;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.entity.BankAccount;
import org.example.enums.TransactionMessage;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

/**
 * Utility for validating bank transaction amounts and balances.
 */
@Component
public class TransactionValidationUtil {
  private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("100000");

  /**
   * Validates that the transaction amount is greater than zero.
   *
   * @param amount transaction amount
   */
  public void validateAmount(@NonNull BigDecimal amount) {
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException(
          TransactionMessage.MINIMUM_TRANSACTION_AMOUNT.getDesc()
      );
    }
  }

  /**
   * Validates whether the account balance remains above the minimum balance.
   *
   * @param account bank account
   * @param amount transaction amount
   */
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
      case ATM -> {
        if (atmRequest == null || tellerRequest != null) {
          throw new IllegalArgumentException(
              "ATM withdrawal requires ATM details only."
          );
        }
      }

      case TELLER -> {
        if (tellerRequest == null || atmRequest != null) {
          throw new IllegalArgumentException(
              "Teller withdrawal requires Teller details only."
          );
        }
      }
    }
  }
}
