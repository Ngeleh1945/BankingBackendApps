package org.example.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Messages representing outcomes and errors for Teller cash withdrawal operations.
 */
@Getter
@RequiredArgsConstructor
public enum CashWithdrawalTellerMessage {
  TELLER_WITHDRAWAL_TRANSACTION_NOT_FOUND("Teller cash withdrawal transaction not found"),
  TELLER_WITHDRAWAL_INVALID_TRANSACTION_TYPE("Transaction is not a cash withdrawal"),
  TELLER_WITHDRAWAL_METADATA_ALREADY_EXISTS("Teller cash withdrawal metadata"
      + " already exists for this transaction"),
  TELLER_WITHDRAWAL_ATM_METADATA_CONFLICT("Cannot create Teller metadata: "
      + "ATM cash withdrawal metadata already exists for this transaction"),
  TELLER_WITHDRAWAL_UNAUTHENTICATED("User is not authenticated"),
  TELLER_WITHDRAWAL_TELLER_ID_MISMATCH(
      "Teller ID in request does not match authenticated teller: expected %s, got %s");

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