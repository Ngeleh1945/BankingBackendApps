package org.example.util;

import java.math.BigDecimal;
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
    if (amount.compareTo(MINIMUM_BALANCE) <= 0) {
      throw new IllegalArgumentException(TransactionMessage.MINIMUM_TRANSACTION_AMOUNT.getDesc());
    }
  }

  /**
   * Validates whether the account balance remains above the minimum balance.
   *
   * @param account bank account
   * @param amount transaction amount
   */
  public boolean validateMinimumBalance(
      @NonNull BankAccount account,
      BigDecimal amount
  ) {
    BigDecimal minBalance = new BigDecimal("100000");
    return account.getBalance().subtract(minBalance).compareTo(amount) < 0;
  }
}
