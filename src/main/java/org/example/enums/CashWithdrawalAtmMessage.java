package org.example.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Messages representing outcomes and errors for ATM cash withdrawal operations.
 */
@Getter
@RequiredArgsConstructor
public enum CashWithdrawalAtmMessage {
  ATM_WITHDRAWAL_TRANSACTION_NOT_FOUND("ATM cash withdrawal transaction not found"),
  ATM_WITHDRAWAL_INVALID_TRANSACTION_TYPE("Transaction is not a cash withdrawal"),
  ATM_WITHDRAWAL_METADATA_ALREADY_EXISTS(
      "ATM cash withdrawal metadata already exists for this transaction"),
  ATM_WITHDRAWAL_TELLER_METADATA_CONFLICT("Cannot create ATM metadata: "
      + "Teller cash withdrawal metadata already exists for this transaction"),
  ATM_WITHDRAWAL_NOT_FOUND("ATM cash withdrawal not found"),
  ATM_WITHDRAWAL_INVALID_DISPENSE_STATUS(
      "Invalid dispense status: %s. Allowed values: SUCCESS, FAILED, PENDING");

  private final String desc;

  /**
   * Formats the message description template using the provided arguments.
   *
   * @param args the arguments referenced by the format specifiers in the description
   * @return the formatted message string
   */
  @Contract(pure = true)
  public @NotNull String format(Object... args) {
    return String.format(desc, args);
  }
}