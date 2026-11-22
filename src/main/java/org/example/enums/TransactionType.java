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
}