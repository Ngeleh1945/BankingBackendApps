package org.example.service;

import java.math.BigDecimal;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.dto.response.TransactionResponse;
import org.example.enums.CashWithdrawalMethod;
import org.springframework.security.core.Authentication;

/**
 * Service interface for managing bank transactions.
 */
public interface TransactionService {
  /**
   * Transfers funds from a sender account to a receiver account.
   *
   * @param senderAccountNumber the account number of the sender
   * @param receiverAccountNumber the account number of the receiver
   * @param amount the amount to transfer
   */
  void transfer(String senderAccountNumber, String receiverAccountNumber, BigDecimal amount);

  /**
   * Performs a cash withdrawal from a bank account.
   *
   * @param accountNumber the account number
   * @param amount the amount to withdraw
   */
  TransactionResponse cashWithdrawal(
      String idempotencyKey,
      String accountNumber,
      BigDecimal amount,
      CashWithdrawalMethod method,
      CashWithdrawalAtmRequest atmRequest,
      CashWithdrawalTellerRequest tellerRequest,
      Authentication authentication
  );

  /**
   * Performs a cash deposit into a bank account.
   *
   * @param accountNumber the account number
   * @param amount the amount to deposit
   */
  TransactionResponse cashDeposit(String depositorIdentityNumber,
                                  String depositorName,
                                  String branchName,
                                  String description,
                                  String accountNumber,
                                  BigDecimal amount,
                                  Authentication authentication);

  /**
   * Deposits cash from a sender account to a receiver account.
   *
   * @param accountNumberSender the account number of the sender
   * @param accountNumberReceiver the account number of the receiver
   * @param amount the amount to deposit
   */
  void cashDepositTo(String accountNumberSender, String accountNumberReceiver, BigDecimal amount);
}