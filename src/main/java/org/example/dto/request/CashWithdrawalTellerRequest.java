package org.example.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Request payload for creating Teller cash withdrawal metadata.
 */
@Getter
@Setter
@Builder
public class CashWithdrawalTellerRequest {

  @NotBlank(message = "Transaction ID cannot be blank")
  private String transactionId;

  @NotBlank(message = "Withdrawer identity number cannot be blank")
  private String withdrawerIdentityNumber;

  @NotBlank(message = "Withdrawer name cannot be blank")
  private String withdrawerName;

  @NotBlank(message = "Withdrawal slip number cannot be blank")
  private String withdrawalSlipNumber;

  @NotBlank(message = "Branch name cannot be blank")
  private String branchName;

  @NotBlank(message = "Teller ID cannot be blank")
  private String tellerId;
}