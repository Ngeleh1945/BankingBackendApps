package org.example.util.implementation;

import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalIdempotencyPayload;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.enums.CashWithdrawalMethod;
import org.example.util.IdempotencyValidationUtil;
import org.springframework.stereotype.Component;

/**
 * Utility implementation for validating idempotency keys and building idempotency payloads.
 */
@Component
@RequiredArgsConstructor
public class IdempotencyValidationUtilImpl implements IdempotencyValidationUtil {
  private static final int IDEMPOTENCY_KEY_MAX_LENGTH = 100;

  @Override
  public void validateIdempotencyKey(String idempotencyKey) {
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      throw new IllegalArgumentException("Idempotency key is required");
    }
    if (idempotencyKey.length() > IDEMPOTENCY_KEY_MAX_LENGTH) {
      throw new IllegalArgumentException(
          "Idempotency key exceeds maximum length of " + IDEMPOTENCY_KEY_MAX_LENGTH
      );
    }
  }

  @Override
  public CashWithdrawalIdempotencyPayload buildIdempotencyPayload(
      String accountNumber,
      BigDecimal amount,
      CashWithdrawalMethod method,
      CashWithdrawalAtmRequest atmRequest,
      CashWithdrawalTellerRequest tellerRequest
  ) {
    return new CashWithdrawalIdempotencyPayload(
        accountNumber,
        amount,
        method,
        method == CashWithdrawalMethod.ATM ? atmRequest.getAtmId() : null,
        method == CashWithdrawalMethod.ATM ? atmRequest.getTerminalId() : null,
        method == CashWithdrawalMethod.ATM ? atmRequest.getReferenceNumber() : null,
        method == CashWithdrawalMethod.ATM ? atmRequest.getDispenseStatus() : null,
        method == CashWithdrawalMethod.TELLER ? tellerRequest.getWithdrawerIdentityNumber() : null,
        method == CashWithdrawalMethod.TELLER ? tellerRequest.getWithdrawerName() : null,
        method == CashWithdrawalMethod.TELLER ? tellerRequest.getWithdrawalSlipNumber() : null,
        method == CashWithdrawalMethod.TELLER ? tellerRequest.getBranchName() : null,
        method == CashWithdrawalMethod.TELLER ? tellerRequest.getTellerId() : null
    );
  }
}
