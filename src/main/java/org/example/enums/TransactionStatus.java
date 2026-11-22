package org.example.enums;

import lombok.Getter;

/**
 * Status values representing the outcome of a transaction.
 */
@Getter
public enum TransactionStatus {
  SUCCESS("Transfer successful"),
  FAILED("Transfer failed");

  private final String desc;

  TransactionStatus(String desc) {
    this.desc = desc;
  }
}