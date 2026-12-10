package org.example.service.implementation;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.constant.BankConstant;
import org.example.dto.common.TransactionHistoryCommand;
import org.example.dto.response.TransactionResponse;
import org.example.entity.BankAccount;
import org.example.entity.TransactionHistory;
import org.example.enums.AnotherTransfer;
import org.example.enums.TransactionMessage;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.repository.BankAccountRepository;
import org.example.service.TransactionHistoryService;
import org.example.service.TransactionService;
import org.example.util.TransactionValidationUtil;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing bank transactions.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

  private final BankAccountRepository bankAccountRepository;
  private final TransactionHistoryService transactionHistoryService;
  private final TransactionValidationUtil transactionValidationUtil;

  private static final String MY_BANK_NAME = BankConstant.bankName;

  @Override
  @Transactional
  public void transfer(
      String senderAccountNumber,
      String receiverAccountNumber,
      BigDecimal amount
  ) {
    BankAccount sender = getAccountNumber(
        senderAccountNumber,
        TransactionMessage.TRANSFER_FAILED_NOTFOUND.getDesc()
    );

    BankAccount receiver = getAccountNumber(
        receiverAccountNumber,
        TransactionMessage.TRANSFER_FAILED_NOTFOUND.getDesc()
    );

    if (senderAccountNumber.equals(receiverAccountNumber)) {
      throw new IllegalArgumentException(
          "Sender and receiver accounts cannot be the same."
      );
    }

    deductBalance(sender, amount);
    creditBalance(receiver, amount);

    transactionHistoryService.createHistory(
        new TransactionHistoryCommand(
            transactionHistoryService.generateTransactionId(),
            senderAccountNumber,
            receiverAccountNumber,
            MY_BANK_NAME,
            MY_BANK_NAME,
            amount,
            TransactionType.TRANSFER_SESAMA.getDesc(),
            TransactionStatus.SUCCESS.getDesc()
        )
    );

    log.info(
        "Transfer succeeded from {} to {}",
        senderAccountNumber,
        receiverAccountNumber
    );
  }

  @Override
  @Transactional
  public void cashWithdrawal(String accountNumber, BigDecimal amount) {
    BankAccount account = getAccountNumber(
        accountNumber,
        TransactionMessage.CASHWITHDRAWAL_FAILED_NOTFOUND.getDesc()
    );

    deductBalance(account, amount);

    transactionHistoryService.createHistory(
        new TransactionHistoryCommand(
            transactionHistoryService.generateTransactionId(),
            accountNumber,
            AnotherTransfer.SENDERORRECEIVER.getDesc(),
            MY_BANK_NAME,
            AnotherTransfer.SENDERORRECEIVERDESC.getDesc(),
            amount,
            TransactionType.CASH_WITHDRAWAL.getDesc(),
            TransactionStatus.SUCCESS.getDesc()
        )
    );

    log.info("Cash withdrawal succeeded for account: {}", accountNumber);
  }

  @Override
  @Transactional
  public TransactionResponse cashDeposit(
      String depositorIdentityNumber,
      String depositorName,
      String branchName,
      String description,
      String accountNumber,
      BigDecimal amount,
      Authentication authentication
  ) {
    BankAccount account = getAccountNumber(
        accountNumber,
        TransactionMessage.CASH_DEPOSIT.getDesc()
    );

    creditBalance(account, amount);

    TransactionHistory history =
        transactionHistoryService.createHistory(
            new TransactionHistoryCommand(
                transactionHistoryService.generateTransactionId(),
                AnotherTransfer.SENDERORRECEIVER.getDesc(),
                accountNumber,
                MY_BANK_NAME,
                MY_BANK_NAME,
                amount,
                TransactionType.CASH_DEPOSIT.getDesc(),
                TransactionStatus.SUCCESS.getDesc()
            )
        );

    transactionHistoryService.createCashDeposit(
        history,
        depositorIdentityNumber,
        depositorName,
        branchName,
        authentication,
        description
    );

    log.info("Cash deposit succeeded for account: {}", accountNumber);

    return TransactionResponse.builder()
        .transactionId(history.getTransactionId())
        .senderAccountNumber(history.getSenderAccountNumber())
        .receiverAccountNumber(history.getReceiverAccountNumber())
        .senderBank(history.getSenderBank())
        .receiverBank(history.getReceiverBank())
        .amount(history.getAmount())
        .transactionType(history.getTransactionType())
        .status(history.getStatus())
        .createdAt(history.getCreatedAt())
        .build();
  }

  @Override
  @Transactional
  public void cashDepositTo(
      String accountNumberSender,
      String accountNumberReceiver,
      BigDecimal amount
  ) {
    BankAccount receiver = getAccountNumber(
        accountNumberReceiver,
        TransactionMessage.CASH_DEPOSIT.getDesc()
    );

    creditBalance(receiver, amount);

    transactionHistoryService.createHistory(
        new TransactionHistoryCommand(
            transactionHistoryService.generateTransactionId(),
            accountNumberSender,
            MY_BANK_NAME,
            accountNumberReceiver,
            MY_BANK_NAME,
            amount,
            TransactionType.CASH_DEPOSIT_TO.getDesc(),
            TransactionStatus.SUCCESS.getDesc()
        )
    );

    log.info(
        "Inter-account cash deposit succeeded from {} to {}",
        accountNumberSender,
        accountNumberReceiver
    );
  }

  private @NotNull BankAccount getAccountNumber(
      String accountNumber,
      String message
  ) {
    return bankAccountRepository.findById(accountNumber)
        .orElseThrow(() -> new IllegalArgumentException(message));
  }

  private void deductBalance(BankAccount account, BigDecimal amount) {
    transactionValidationUtil.validateAmount(amount);
    transactionValidationUtil.validateMinimumBalance(account, amount);

    account.setBalance(account.getBalance().subtract(amount));
    bankAccountRepository.save(account);
  }

  private void creditBalance(BankAccount account, BigDecimal amount) {
    transactionValidationUtil.validateAmount(amount);

    account.setBalance(account.getBalance().add(amount));
    bankAccountRepository.save(account);
  }
}