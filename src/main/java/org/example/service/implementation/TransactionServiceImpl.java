package org.example.service.implementation;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.constant.BankConstant;
import org.example.dto.common.TransactionHistoryCommand;
import org.example.dto.response.TransactionResponse;
import org.example.entity.BankAccount;
import org.example.entity.CashDeposit;
import org.example.entity.TransactionHistory;
import org.example.enums.AnotherTransfer;
import org.example.enums.TransactionMessage;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.repository.BankAccountRepository;
import org.example.repository.CashDepositRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.TransactionService;
import org.example.util.AuthenticationUtil;
import org.example.util.TransactionValidationUtil;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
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
  private final CashDepositRepository cashDepositRepository;
  private final TransactionHistoryRepository transactionHistoryRepository;
  private final AuthenticationUtil authenticationUtil;
  private final TransactionValidationUtil transactionValidationUtil;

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
    transactionHistory(
        new TransactionHistoryCommand(
            generateTransactionId().toUpperCase(),
            senderAccountNumber,
            receiverAccountNumber,
            MY_BANK_NAME,
            MY_BANK_NAME,
            amount,
            TransactionType.TRANSFER_SESAMA.getDesc(),
            TransactionStatus.SUCCESS.getDesc()
        )
    );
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
    transactionHistory(
        new TransactionHistoryCommand(
            generateTransactionId().toUpperCase(),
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
      Authentication authentication) {

    BankAccount account = getAccountNumber(
        accountNumber,
        TransactionMessage.CASH_DEPOSIT.getDesc()
    );

    creditBalance(account, amount);

    String transactionId = generateTransactionId().toUpperCase();

    TransactionHistory history = transactionHistory(
        new TransactionHistoryCommand(
            transactionId,
            AnotherTransfer.SENDERORRECEIVER.getDesc(),
            accountNumber,
            MY_BANK_NAME,
            MY_BANK_NAME,
            amount,
            TransactionType.CASH_DEPOSIT.getDesc(),
            TransactionStatus.SUCCESS.getDesc()
        )
    );

    deposit(history, depositorIdentityNumber, depositorName,
        branchName, authentication, description);

    log.info("Cash deposit succeeded for account: {}", accountNumber);

    return TransactionResponse
        .builder()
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
  public void cashDepositTo(String accountNumberSender, String accountNumberReceiver,
                            BigDecimal amount) {
    BankAccount receiver =
        getAccountNumber(accountNumberReceiver, TransactionMessage.CASH_DEPOSIT.getDesc());
    creditBalance(receiver, amount);
    transactionHistory(
        new TransactionHistoryCommand(
            generateTransactionId().toUpperCase(),
            accountNumberSender,
            MY_BANK_NAME,
            accountNumberReceiver,
            MY_BANK_NAME,
            amount,
            TransactionType.CASH_DEPOSIT_TO.getDesc(),
            TransactionStatus.SUCCESS.getDesc()
        )
    );
    log.info("Inter-account cash deposit succeeded from {} to {}", accountNumberSender,
        accountNumberReceiver);
  }

  private @NotNull BankAccount getAccountNumber(String accountNumber, String message) {
    return bankAccountRepository
        .findById(accountNumber)
        .orElseThrow(() -> new IllegalArgumentException(message));
  }

  private void deductBalance(BankAccount account, BigDecimal amount) {
    if (transactionValidationUtil.validateMinimumBalance(account, amount)) {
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

  private @NotNull TransactionHistory transactionHistory(
      @NotNull TransactionHistoryCommand command) {
    TransactionHistory transactionHistory = new TransactionHistory();
    transactionHistory.setTransactionId(
        command.transactionId() != null
            ? command.transactionId().toUpperCase()
            : generateTransactionId().toUpperCase()
    );
    transactionHistory.setSenderAccountNumber(command.senderAccountNumber());
    transactionHistory.setSenderBank(command.senderBank().toUpperCase());
    transactionHistory.setReceiverAccountNumber(command.receiverAccountNumber());
    transactionHistory.setReceiverBank(command.receiverBank().toUpperCase());
    transactionHistory.setAmount(command.amount());
    transactionHistory.setTransactionType(command.type().toUpperCase());
    transactionHistory.setStatus(command.status().toUpperCase());

    return transactionHistoryRepository.save(transactionHistory);
  }

  private void deposit(
      TransactionHistory transaction,
      String depositorIdentityNumber,
      String depositorName,
      String branchName,
      Authentication authentication,
      String description
  ) {
    CashDeposit cashDeposit = new CashDeposit();
    cashDeposit.setTransactionId(transaction);
    cashDeposit.setDepositorIdentityNumber(depositorIdentityNumber);
    cashDeposit.setDepositorName(depositorName);
    cashDeposit.setDepositSlipNumber(generateDepositSlipNumber());
    cashDeposit.setBranchName(branchName);
    cashDeposit.setTellerId(authenticationUtil.getAuthenticatedEmployeeId(authentication));
    cashDeposit.setDescription(description);

    cashDepositRepository.save(cashDeposit);
  }

  private @NonNull String generateDepositSlipNumber() {
    String date = Instant.now()
        .atZone(ZoneOffset.UTC)
        .format(DateTimeFormatter.BASIC_ISO_DATE);

    String uniqueCode = UUID.randomUUID()
        .toString()
        .substring(0, 8)
        .toUpperCase();

    return "CD-" + date + "-" + uniqueCode;
  }
}