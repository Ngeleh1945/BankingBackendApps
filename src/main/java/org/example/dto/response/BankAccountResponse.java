package org.example.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

/**
 * Data Transfer Object (DTO) for returning Bank Accounts payload.
 */
@Getter
@Builder
public class BankAccountResponse {
  private String accountNumber;
  private BigDecimal balance;
  private String accountType;
  private String nik;
}
