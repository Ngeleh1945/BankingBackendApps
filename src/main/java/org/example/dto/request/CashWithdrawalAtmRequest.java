package org.example.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Request payload for creating ATM cash withdrawal metadata.
 */
@Getter
@Setter
@Builder
public class CashWithdrawalAtmRequest {

  @NotBlank(message = "Transaction ID cannot be blank")
  private String transactionId;

  @NotBlank(message = "ATM ID cannot be blank")
  private String atmId;

  @NotBlank(message = "Terminal ID cannot be blank")
  private String terminalId;

  @NotBlank(message = "Reference number cannot be blank")
  private String referenceNumber;

  @NotBlank(message = "Dispense status cannot be blank")
  private String dispenseStatus;
}