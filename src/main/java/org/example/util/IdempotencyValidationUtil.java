package org.example.util;

import java.math.BigDecimal;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalIdempotencyPayload;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.enums.CashWithdrawalMethod;

/**
 * Utility interface for validating idempotency keys and building idempotency payloads.
 */
public interface IdempotencyValidationUtil {

  /**
   * Validates that the provided idempotency key meets format and presence requirements.
   *
   * @param idempotencyKey client-supplied idempotency key for the request
   */
  void validateIdempotencyKey(String idempotencyKey);

  /**
   * Builds a cash withdrawal idempotency payload from the request parameters and channel details.
   *
   * @param accountNumber source account number from which funds are withdrawn
   * @param amount        withdrawal amount
   * @param method        cash withdrawal channel or method
   * @param atmRequest    ATM-specific withdrawal details, or {@code null} if not an ATM withdrawal
   * @param tellerRequest teller-specific withdrawal details,
   *                      or {@code null} if not a teller withdrawal
   * @return a populated {@link CashWithdrawalIdempotencyPayload} instance
   */
  CashWithdrawalIdempotencyPayload buildIdempotencyPayload(
      String accountNumber,
      BigDecimal amount,
      CashWithdrawalMethod method,
      CashWithdrawalAtmRequest atmRequest,
      CashWithdrawalTellerRequest tellerRequest
  );
}