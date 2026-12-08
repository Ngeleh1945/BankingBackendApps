package org.example.dto.request;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.Authentication;

/**
 * Request payload for processing a cash deposit transaction.
 */
@Getter
@Setter
@Builder
public class CashDepositRequest {
  private String depositorIdentityNumber;
  private String depositorName;
  private String branchName;
  private String description;
  private String receiverAccountNumber;
  private String receiverBank;
  private BigDecimal amount;
  private String transactionType;
}