package org.example.dto.request;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Request payload for processing a cash deposit transaction.
 */
@Getter
@Setter
@Builder
public class CashDepositRequest {
  private String senderAccountNumber;
  private String senderBank;
  private String receiverAccountNumber;
  private String receiverBank;
  private BigDecimal amount;
  private String transactionType;
}