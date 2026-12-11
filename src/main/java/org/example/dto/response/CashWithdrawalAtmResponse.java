package org.example.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response payload containing ATM cash withdrawal metadata details.
 */
@Getter
@Builder
public class CashWithdrawalAtmResponse {

  private String withdrawalId;
  private String transactionId;
  private String atmId;
  private String terminalId;
  private String referenceNumber;
  private String dispenseStatus;
  private Instant createdAt;
}