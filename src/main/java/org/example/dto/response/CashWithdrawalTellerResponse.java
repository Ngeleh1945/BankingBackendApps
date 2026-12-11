package org.example.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response payload containing Teller cash withdrawal metadata details.
 */
@Getter
@Builder
public class CashWithdrawalTellerResponse {

  private String withdrawalId;
  private String transactionId;
  private String withdrawerIdentityNumber;
  private String withdrawerName;
  private String withdrawalSlipNumber;
  private String branchName;
  private String tellerId;
  private Instant createdAt;
}