package org.example.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response payload containing details of a processed transaction.
 */
@Getter
@Builder
public class TransactionResponse {
  private String transactionId;
  private String senderAccountNumber;
  private String senderBank;
  private String receiverAccountNumber;
  private String receiverBank;
  private BigDecimal amount;
  private String transactionType;
  private String status;
  private Instant createdAt;
}