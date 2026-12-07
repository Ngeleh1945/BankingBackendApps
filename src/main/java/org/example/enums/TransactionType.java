package org.example.enums;

import lombok.Getter;

/**
 * Types of banking transactions supported by the system.
 */
@Getter
public enum TransactionType {
  TRANSFER_SESAMA("Same-bank transfer"),
  CASH_WITHDRAWAL("Cash withdrawal"),
  CASH_DEPOSIT("Cash deposit"),
  CASH_DEPOSIT_TO("Cash deposit to another account");

  private final String desc;

  TransactionType(String desc) {
    this.desc = desc;
  }

  /**
   * Formats the message description template using the provided arguments.
   *
   * @param args the arguments referenced by the format specifiers in the description
   * @return the formatted message string
   */
  public String format(Object... args) {
    return String.format(desc, args);
  }
}