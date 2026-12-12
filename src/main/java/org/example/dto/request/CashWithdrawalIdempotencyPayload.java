package org.example.dto.request;

import java.math.BigDecimal;
import org.example.enums.CashWithdrawalMethod;

/**
 * Payload record used to compute a canonical request hash for idempotent cash withdrawal requests.
 *
 * @param accountNumber            source account number from which funds are withdrawn
 * @param amount                   withdrawal amount
 * @param method                   cash withdrawal channel or method
 * @param atmId                    ATM identifier when withdrawing via ATM
 * @param terminalId               terminal identifier associated with the withdrawal
 * @param referenceNumber          external or transaction reference number
 * @param dispenseStatus           cash dispensing status reported by the channel
 * @param withdrawerIdentityNumber identity document number of the person withdrawing cash
 * @param withdrawerName           full name of the person withdrawing cash
 * @param withdrawalSlipNumber     teller withdrawal slip number
 * @param branchName               branch name handling the withdrawal
 * @param tellerId                 identifier of the teller processing the withdrawal
 */
public record CashWithdrawalIdempotencyPayload(
    String accountNumber,
    BigDecimal amount,
    CashWithdrawalMethod method,
    String atmId,
    String terminalId,
    String referenceNumber,
    String dispenseStatus,
    String withdrawerIdentityNumber,
    String withdrawerName,
    String withdrawalSlipNumber,
    String branchName,
    String tellerId
) {}