package org.example.enums;

import lombok.Getter;

/**
 * Messages representing outcomes and errors for banking transaction operations.
 */
@Getter
public enum TransactionMessage {
  TRANSFER_FAILED_NOTFOUND("Transfer failed: sender account number not found"),
  CASHWITHDRAWAL_FAILED_NOTFOUND("Cash withdrawal failed: invalid account number!"),
  CASH_DEPOSIT("Cash deposit failed: invalid account number!"),
  INSUFFICIENT_BALANCE("Transaction failed: insufficient balance!"),
  MINIMUM_TRANSACTION_AMOUNT("Transaction amount must be greater than zero"),;

  private final String desc;

  TransactionMessage(String desc) {
    this.desc = desc;
  }
}