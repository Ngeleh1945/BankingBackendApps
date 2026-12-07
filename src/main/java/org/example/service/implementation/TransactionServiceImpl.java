package org.example.service.implementation;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.constant.BankConstant;
import org.example.dto.response.TransactionResponse;
import org.example.entity.BankAccount;
import org.example.entity.TransactionHistory;
import org.example.enums.AnotherTransfer;
import org.example.enums.TransactionMessage;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.repository.BankAccountRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.TransactionService;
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
  private final TransactionHistoryRepository transactionHistoryRepository;
  private static final String MY_BANK_NAME = BankConstant.bankName;

  @Override
  @Transactional
  public void transfer(String senderAccountNumber, String receiverAccountNumber,
                       BigDecimal amount) {
    BankAccount sender =
        getAccountNumber(
            senderAccountNumber, TransactionMessage.TRANSFER_FAILED_NOTFOUND.getDesc()
        );
    BankAccount receiver =
        getAccountNumber(
            receiverAccountNumber, TransactionMessage.TRANSFER_FAILED_NOTFOUND.getDesc()
        );

    deductBalance(sender, amount);
    creditBalance(receiver, amount);
    transferHistory(senderAccountNumber, receiverAccountNumber, MY_BANK_NAME, MY_BANK_NAME, amount,
        TransactionType.TRANSFER_SESAMA.getDesc(), TransactionStatus.SUCCESS.getDesc());
    log.info("Transfer succeeded from {} to {}", senderAccountNumber, receiverAccountNumber);
  }

  @Override
  @Transactional
  public void cashWithdrawal(String accountNumber, BigDecimal amount) {
    BankAccount account =
        getAccountNumber(
            accountNumber, TransactionMessage.CASHWITHDRAWAL_FAILED_NOTFOUND.getDesc()
        );
    deductBalance(account, amount);
    transferHistory(accountNumber, AnotherTransfer.SENDERORRECEIVER.getDesc(), MY_BANK_NAME,
        AnotherTransfer.SENDERORRECEIVERDESC.getDesc(), amount,
        TransactionType.CASH_WITHDRAWAL.getDesc(),
        TransactionStatus.SUCCESS.getDesc());
    log.info("Cash withdrawal succeeded for account: {}", accountNumber);
  }

  @Override
  @Transactional
  public TransactionResponse cashDeposit(
      String accountNumber,
      BigDecimal amount,
      Authentication authentication) {

    BankAccount account = getAccountNumber(
        accountNumber,
        TransactionMessage.CASH_DEPOSIT.getDesc()
    );

    creditBalance(account, amount);

    TransactionHistory history = transferHistory(
        AnotherTransfer.SENDERORRECEIVER.getDesc(),
        accountNumber,
        MY_BANK_NAME,
        MY_BANK_NAME,
        amount,
        TransactionType.CASH_DEPOSIT.getDesc(),
        TransactionStatus.SUCCESS.getDesc()
    );

    log.info("Cash deposit succeeded for account: {}", accountNumber);

    return TransactionResponse
        .builder()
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
  public void cashDepositTo(String accountNumberSender, String accountNumberReceiver,
                            BigDecimal amount) {
    BankAccount receiver =
        getAccountNumber(accountNumberSender, TransactionMessage.CASH_DEPOSIT.name());
    creditBalance(receiver, amount);
    transferHistory(accountNumberSender, MY_BANK_NAME, accountNumberReceiver, MY_BANK_NAME, amount,
        TransactionType.CASH_DEPOSIT_TO.name(), TransactionStatus.SUCCESS.name());
    log.info("Inter-account cash deposit succeeded from {} to {}", accountNumberSender,
        accountNumberReceiver);
  }

  private @NotNull BankAccount getAccountNumber(String accountNumber, String message) {
    return bankAccountRepository
        .findById(accountNumber)
        .orElseThrow(() -> new IllegalArgumentException(message));
  }

  private void deductBalance(BankAccount account, BigDecimal amount) {
    if (balanceValidation(account, amount)) {
      throw new IllegalArgumentException(TransactionMessage.INSUFFICIENT_BALANCE.name());
    }
    account.setBalance(account
        .getBalance()
        .subtract(amount));
    bankAccountRepository.save(account);
  }

  private void creditBalance(@NotNull BankAccount account, BigDecimal amount) {
    account.setBalance(account
        .getBalance()
        .add(amount));
    bankAccountRepository.save(account);
  }

  private boolean balanceValidation(@NotNull BankAccount bankAccount, BigDecimal amount) {
    BigDecimal minBalance = new BigDecimal("100000");
    return bankAccount
        .getBalance()
        .subtract(amount)
        .compareTo(minBalance) < 0;
  }

  private @NotNull String generateTransactionId() {
    String uuid = UUID
        .randomUUID()
        .toString()
        .replace("-", "");
    String date = Instant
        .now()
        .toString()
        .replace("-", "");
    return "TX - " + date + "-" + uuid.substring(0, 8);
  }

  private @NotNull TransactionHistory transferHistory(String senderAccountNumber,
                                                      String receiverAccountNumber,
                                                      @NotNull String senderBank,
                                                      @NotNull String receiverBank,
                                                      BigDecimal amount, @NotNull String type,
                                                      @NotNull String status) {
    TransactionHistory mutasi = new TransactionHistory();
    mutasi.setTransactionId(generateTransactionId().toUpperCase());
    mutasi.setSenderAccountNumber(senderAccountNumber);
    mutasi.setSenderBank(senderBank.toUpperCase());
    mutasi.setReceiverAccountNumber(receiverAccountNumber);
    mutasi.setReceiverBank(receiverBank.toUpperCase());
    mutasi.setAmount(amount);
    mutasi.setTransactionType(type.toUpperCase());
    mutasi.setStatus(status.toUpperCase());

    return transactionHistoryRepository.save(mutasi);
  }
}