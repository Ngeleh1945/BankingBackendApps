package org.example.dto.common;

import java.math.BigDecimal;
import org.jetbrains.annotations.NotNull;

/**
 * Command object carrying transaction history details for recording mutations.
 *
 * @param transactionId         optional transaction identifier; generated if null
 * @param senderAccountNumber   account number of the sender, if applicable
 * @param receiverAccountNumber account number of the receiver, if applicable
 * @param senderBank            name of the sending bank
 * @param receiverBank          name of the receiving bank
 * @param amount                transaction amount
 * @param type                  transaction type description
 * @param status                transaction status description
 */
public record TransactionHistoryCommand(
    String transactionId,
    String senderAccountNumber,
    String receiverAccountNumber,
    @NotNull String senderBank,
    @NotNull String receiverBank,
    @NotNull BigDecimal amount,
    @NotNull String type,
    @NotNull String status
) {
}