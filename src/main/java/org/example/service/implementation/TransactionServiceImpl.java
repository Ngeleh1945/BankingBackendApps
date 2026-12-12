
package org.example.service.implementation;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.constant.BankConstant;
import org.example.dto.common.TransactionHistoryCommand;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalIdempotencyPayload;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.dto.response.TransactionResponse;
import org.example.entity.BankAccount;
import org.example.entity.TransactionHistory;
import org.example.enums.AnotherTransfer;
import org.example.enums.CashWithdrawalMethod;
import org.example.enums.TransactionMessage;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.repository.BankAccountRepository;
import org.example.service.CashWithdrawalAtmService;
import org.example.service.CashWithdrawalTellerService;
import org.example.service.IdempotencyService;
import org.example.service.TransactionHistoryService;
import org.example.service.TransactionService;
import org.example.util.AuthenticationUtil;
import org.example.util.RequestHashUtil;
import org.example.util.TransactionIdentifierGenerator;
import org.example.util.TransactionValidationUtil;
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

  private final AuthenticationUtil authenticationUtil;
  private final BankAccountRepository bankAccountRepository;
  private final CashWithdrawalAtmService cashWithdrawalAtmService;
  private final CashWithdrawalTellerService cashWithdrawalTellerService;
  private final IdempotencyService idempotencyService;
  private final RequestHashUtil requestHashUtil;
  private final TransactionHistoryService transactionHistoryService;
  private final TransactionIdentifierGenerator transactionIdentifierGenerator;
  private final TransactionValidationUtil transactionValidationUtil;

  private static final String MY_BANK_NAME = BankConstant.bankName;
  private static final String OPERATION_TYPE_CASH_WITHDRAWAL = "CASH_WITHDRAWAL";
  private static final int IDEMPOTENCY_KEY_MAX_LENGTH = 100;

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
            transactionIdentifierGenerator.generateTransactionId(),
            senderAccountNumber,
            MY_BANK_NAME,
            receiverAccountNumber,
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
  public TransactionResponse cashWithdrawal(
      String idempotencyKey,
      String accountNumber,
      BigDecimal amount,
      CashWithdrawalMethod method,
      CashWithdrawalAtmRequest atmRequest,
      CashWithdrawalTellerRequest tellerRequest,
      Authentication authentication
  ) {
    // Validate idempotency key
    validateIdempotencyKey(idempotencyKey);

    // Validate withdrawal request (method and corresponding request DTO)
    transactionValidationUtil.validateWithdrawalRequest(
        method,
        atmRequest,
        tellerRequest
    );

    // Build idempotency payload from request
    CashWithdrawalIdempotencyPayload idempotencyPayload = buildIdempotencyPayload(
        accountNumber, amount, method, atmRequest, tellerRequest
    );

    // Generate request hash
    String requestHash = requestHashUtil.generateHash(idempotencyPayload);

    // Get authenticated employee ID as owner identifier
    String ownerIdentifier = authenticationUtil.getAuthenticatedEmployeeId(authentication);

    // Acquire and validate idempotency record
    var acquisition = idempotencyService.acquireAndValidateRequest(
        ownerIdentifier,
        OPERATION_TYPE_CASH_WITHDRAWAL,
        idempotencyKey,
        requestHash
    );

    // If request was already completed, return the stored response
    if (!acquisition.newlyCreated() && acquisition.previousResponse() != null) {
      log.info("Returning cached response for idempotency key: {}", idempotencyKey);
      return acquisition.previousResponse();
    }

    // Proceed with the withdrawal operation
    BankAccount account = getAccountNumber(
        accountNumber,
        TransactionMessage.CASHWITHDRAWAL_FAILED_NOTFOUND.getDesc()
    );

    deductBalance(account, amount);

    TransactionHistory history = transactionHistoryService.createHistory(
        new TransactionHistoryCommand(
            transactionIdentifierGenerator.generateTransactionId(),
            accountNumber,
            MY_BANK_NAME,
            AnotherTransfer.SENDERORRECEIVER.getDesc(),
            AnotherTransfer.SENDERORRECEIVERDESC.getDesc(),
            amount,
            TransactionType.CASH_WITHDRAWAL.getDesc(),
            TransactionStatus.SUCCESS.getDesc()
        )
    );

    String transactionId = history.getTransactionId();

    switch (method) {
      case ATM -> {
        CashWithdrawalAtmRequest request =
            CashWithdrawalAtmRequest.builder()
                .transactionId(transactionId)
                .atmId(atmRequest.getAtmId())
                .terminalId(atmRequest.getTerminalId())
                .referenceNumber(atmRequest.getReferenceNumber())
                .dispenseStatus("SUCCESS")
                .build();

        cashWithdrawalAtmService.createAtmWithdrawal(request);

        log.info(
            "ATM cash withdrawal succeeded. Transaction ID: {}",
            transactionId
        );
      }

      case TELLER -> {
        CashWithdrawalTellerRequest request =
            CashWithdrawalTellerRequest.builder()
                .transactionId(transactionId)
                .withdrawerIdentityNumber(
                    tellerRequest.getWithdrawerIdentityNumber()
                )
                .withdrawerName(tellerRequest.getWithdrawerName())
                .withdrawalSlipNumber(
                    tellerRequest.getWithdrawalSlipNumber()
                )
                .branchName(tellerRequest.getBranchName())
                .tellerId(tellerRequest.getTellerId())
                .build();

        cashWithdrawalTellerService.createTellerWithdrawal(
            request,
            authentication
        );

        log.info(
            "Teller cash withdrawal succeeded. Transaction ID: {}",
            transactionId
        );
      }

      default -> throw new IllegalArgumentException(
          "Unsupported cash withdrawal method: " + method
      );
    }

    TransactionResponse response = TransactionResponse.builder()
        .transactionId(history.getTransactionId())
        .senderAccountNumber(history.getSenderAccountNumber())
        .senderBank(history.getSenderBank())
        .receiverAccountNumber(history.getReceiverAccountNumber())
        .receiverBank(history.getReceiverBank())
        .amount(history.getAmount())
        .transactionType(history.getTransactionType())
        .status(history.getStatus())
        .createdAt(history.getCreatedAt())
        .build();

    // Serialize and store the response for future idempotent retries
    String responseBody = requestHashUtil.serialize(response);
    idempotencyService.completeRequest(acquisition.idempotencyRecord(), responseBody);

    return response;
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
                transactionIdentifierGenerator.generateTransactionId(),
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
            transactionIdentifierGenerator.generateTransactionId(),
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

  private void validateIdempotencyKey(String idempotencyKey) {
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      throw new IllegalArgumentException("Idempotency key is required");
    }
    if (idempotencyKey.length() > IDEMPOTENCY_KEY_MAX_LENGTH) {
      throw new IllegalArgumentException(
          "Idempotency key exceeds maximum length of " + IDEMPOTENCY_KEY_MAX_LENGTH
      );
    }
  }

  private CashWithdrawalIdempotencyPayload buildIdempotencyPayload(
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

  private @NonNull BankAccount getAccountNumber(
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

  private void creditBalance(
      @NonNull BankAccount account,
      BigDecimal amount
  ) {
    transactionValidationUtil.validateAmount(amount);

    account.setBalance(account.getBalance().add(amount));
    bankAccountRepository.save(account);
  }
}
